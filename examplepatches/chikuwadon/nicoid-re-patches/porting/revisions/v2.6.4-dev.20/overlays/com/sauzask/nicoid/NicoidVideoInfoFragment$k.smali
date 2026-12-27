.class public Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;
.super Ljava/lang/Object;
.source ""

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lcom/sauzask/nicoid/NicoidVideoInfoFragment;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x1
    name = "k"
.end annotation


# instance fields
.field public a:Landroid/graphics/Bitmap;

.field public b:Landroid/widget/ImageView;
.field public imageKey319:Ljava/lang/String;
.field public owner319:Ljava/lang/ref/WeakReference;


# direct methods
.method public constructor <init>(Lcom/sauzask/nicoid/NicoidVideoInfoFragment;Landroid/graphics/Bitmap;Landroid/widget/ImageView;)V
    .registers 6

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->a:Landroid/graphics/Bitmap;

    iput-object p3, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->b:Landroid/widget/ImageView;

    invoke-virtual {p3}, Landroid/view/View;->getId()I
    move-result v0
    const v1, 0x7f0801b2
    if-ne v0,v1,:untracked319
    new-instance v0, Ljava/lang/ref/WeakReference;
    invoke-direct {v0,p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    iput-object v0,p0,Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->owner319:Ljava/lang/ref/WeakReference;
    :untracked319
    return-void
.end method


# virtual methods
.method public run()V
    .registers 5

    iget-object v0, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->b:Landroid/widget/ImageView;

    iget-object v1, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->a:Landroid/graphics/Bitmap;

    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setImageBitmap(Landroid/graphics/Bitmap;)V

    iget-object v0, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->b:Landroid/widget/ImageView;

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    iget-object v0, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->owner319:Ljava/lang/ref/WeakReference;
    if-eqz v0,:done319
    invoke-virtual {v0},Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0,Lcom/sauzask/nicoid/NicoidVideoInfoFragment;
    iget-object v1, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->b:Landroid/widget/ImageView;
    iget-object v2, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->a:Landroid/graphics/Bitmap;
    iget-object v3, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;->imageKey319:Ljava/lang/String;
    invoke-static {v0,v1,v2,v3}, Le/e/a/SharedThumbnail319;->loaded(Lcom/sauzask/nicoid/NicoidVideoInfoFragment;Landroid/widget/ImageView;Landroid/graphics/Bitmap;Ljava/lang/String;)V

    :done319
    return-void
.end method
