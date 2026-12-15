.class public final synthetic Lfeq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/media/MediaPlayer$OnVideoSizeChangedListener;


# instance fields
.field public final synthetic a:[Z

.field public final synthetic b:Landroid/view/TextureView;


# direct methods
.method public synthetic constructor <init>([ZLandroid/view/TextureView;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfeq;->a:[Z

    .line 5
    .line 6
    iput-object p2, p0, Lfeq;->b:Landroid/view/TextureView;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onVideoSizeChanged(Landroid/media/MediaPlayer;II)V
    .locals 0

    .line 1
    iget-object p2, p0, Lfeq;->a:[Z

    .line 2
    .line 3
    const/4 p3, 0x0

    .line 4
    aget-boolean p2, p2, p3

    .line 5
    .line 6
    if-nez p2, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lfeq;->b:Landroid/view/TextureView;

    .line 9
    .line 10
    invoke-static {p0, p1}, Lffh;->a(Landroid/view/TextureView;Landroid/media/MediaPlayer;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method
