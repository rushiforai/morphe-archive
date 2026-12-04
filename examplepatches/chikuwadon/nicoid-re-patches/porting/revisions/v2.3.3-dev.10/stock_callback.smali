.class public Le/e/a/y0$d;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;


# instance fields
.field public a:Landroid/graphics/Bitmap;

.field public b:Landroid/widget/ImageView;

.field public c:Ljava/lang/String;


# virtual methods
.method public run()V
    .registers 4

    iget-object v0, p0, Le/e/a/y0$d;->c:Ljava/lang/String;
    iget-object v1, p0, Le/e/a/y0$d;->b:Landroid/widget/ImageView;
    invoke-virtual {v1}, Landroid/widget/ImageView;->getTag()Ljava/lang/Object;
    move-result-object v1
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :cond_36

    iget-object v0, p0, Le/e/a/y0$d;->a:Landroid/graphics/Bitmap;
    if-eqz v0, :cond_21

    iget-object v1, p0, Le/e/a/y0$d;->b:Landroid/widget/ImageView;
    invoke-static {v1, v0}, Le/e/a/FlatUi191;->stockImage240(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V

    sget-object v0, Le/e/a/y0;->i:Ljava/util/HashMap;
    iget-object v1, p0, Le/e/a/y0$d;->c:Ljava/lang/String;
    iget-object v2, p0, Le/e/a/y0$d;->b:Landroid/widget/ImageView;
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    goto :goto_29

    :cond_21
    iget-object v0, p0, Le/e/a/y0$d;->b:Landroid/widget/ImageView;
    const v1, 0x7f07008b
    invoke-static {v0, v1}, Le/e/a/FlatUi191;->stockPlaceholder240(Landroid/widget/ImageView;I)V

    :goto_29
    iget-object v0, p0, Le/e/a/y0$d;->b:Landroid/widget/ImageView;
    const/4 v1, 0x0
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setVisibility(I)V
    iget-object v0, p0, Le/e/a/y0$d;->b:Landroid/widget/ImageView;
    const-string v1, ""
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setTag(Ljava/lang/Object;)V

    :cond_36
    return-void
.end method
