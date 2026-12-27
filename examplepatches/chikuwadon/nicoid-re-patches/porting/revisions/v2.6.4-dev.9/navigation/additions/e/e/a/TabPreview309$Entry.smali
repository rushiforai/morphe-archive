.class final Le/e/a/TabPreview309$Entry;
.super Ljava/lang/Object;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/TabPreview309;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x18
    name = "Entry"
.end annotation


# instance fields
.field final count:I

.field final created:J

.field final epoch:J

.field final first:I

.field final folder:I

.field final height:I

.field final item:Ljava/lang/String;

.field final model:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Le/e/a/SavedTabs227$Tab;",
            ">;"
        }
    .end annotation
.end field

.field final networkEpoch:J

.field final owner:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Landroid/app/Activity;",
            ">;"
        }
    .end annotation
.end field

.field final screen:Ljava/lang/String;

.field final top:I

.field final type:I

.field final url:Ljava/lang/String;

.field final view:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Landroid/view/View;",
            ">;"
        }
    .end annotation
.end field

.field final width:I


# direct methods
.method constructor <init>(Landroid/app/Activity;Landroid/view/View;Le/e/a/SavedTabs227$Tab;JJJ)V
    .registers 11

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/lang/ref/WeakReference;

    invoke-direct {v0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object v0, p0, Le/e/a/TabPreview309$Entry;->owner:Ljava/lang/ref/WeakReference;

    new-instance p1, Ljava/lang/ref/WeakReference;

    invoke-direct {p1, p2}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Le/e/a/TabPreview309$Entry;->view:Ljava/lang/ref/WeakReference;

    new-instance p1, Ljava/lang/ref/WeakReference;

    invoke-direct {p1, p3}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Le/e/a/TabPreview309$Entry;->model:Ljava/lang/ref/WeakReference;

    iget-object p1, p3, Le/e/a/SavedTabs227$Tab;->url:Ljava/lang/String;

    iput-object p1, p0, Le/e/a/TabPreview309$Entry;->url:Ljava/lang/String;

    iget-object p1, p3, Le/e/a/SavedTabs227$Tab;->item:Ljava/lang/String;

    iput-object p1, p0, Le/e/a/TabPreview309$Entry;->item:Ljava/lang/String;

    iget-object p1, p3, Le/e/a/SavedTabs227$Tab;->screen:Ljava/lang/String;

    iput-object p1, p0, Le/e/a/TabPreview309$Entry;->screen:Ljava/lang/String;

    iget p1, p3, Le/e/a/SavedTabs227$Tab;->type:I

    iput p1, p0, Le/e/a/TabPreview309$Entry;->type:I

    iget p1, p3, Le/e/a/SavedTabs227$Tab;->folder:I

    iput p1, p0, Le/e/a/TabPreview309$Entry;->folder:I

    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    move-result p1

    iput p1, p0, Le/e/a/TabPreview309$Entry;->width:I

    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    move-result p1

    iput p1, p0, Le/e/a/TabPreview309$Entry;->height:I

    iput-wide p4, p0, Le/e/a/TabPreview309$Entry;->created:J

    iput-wide p6, p0, Le/e/a/TabPreview309$Entry;->epoch:J

    iput-wide p8, p0, Le/e/a/TabPreview309$Entry;->networkEpoch:J

    const/4 p1, 0x0

    # invokes: Le/e/a/TabPreview309;->findList(Landroid/view/View;I)Landroid/widget/ListView;
    invoke-static {p2, p1}, Le/e/a/TabPreview309;->access$2(Landroid/view/View;I)Landroid/widget/ListView;

    move-result-object p3

    if-nez p3, :cond_47

    const/4 p4, 0x0

    goto :goto_4b

    :cond_47
    invoke-virtual {p3}, Landroid/widget/ListView;->getFirstVisiblePosition()I

    move-result p4

    :goto_4b
    iput p4, p0, Le/e/a/TabPreview309$Entry;->first:I

    if-nez p3, :cond_51

    const/4 p4, 0x0

    goto :goto_55

    :cond_51
    invoke-virtual {p3, p1}, Landroid/widget/ListView;->getChildAt(I)Landroid/view/View;

    move-result-object p4

    :goto_55
    if-eqz p4, :cond_5c

    invoke-virtual {p4}, Landroid/view/View;->getTop()I

    move-result p2

    goto :goto_60

    :cond_5c
    invoke-virtual {p2}, Landroid/view/View;->getScrollY()I

    move-result p2

    :goto_60
    iput p2, p0, Le/e/a/TabPreview309$Entry;->top:I

    if-eqz p3, :cond_68

    invoke-virtual {p3}, Landroid/widget/ListView;->getCount()I

    move-result p1

    :cond_68
    iput p1, p0, Le/e/a/TabPreview309$Entry;->count:I

    return-void
.end method


# virtual methods
.method live(Landroid/app/Activity;Landroid/view/View;Le/e/a/SavedTabs227$Tab;JJJ)Z
    .registers 12

    iget-object v0, p0, Le/e/a/TabPreview309$Entry;->owner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/Activity;

    if-eqz v0, :cond_62

    invoke-virtual {v0}, Landroid/app/Activity;->isDestroyed()Z

    move-result v1

    if-nez v1, :cond_62

    invoke-virtual {v0}, Landroid/app/Activity;->isFinishing()Z

    move-result v1

    if-nez v1, :cond_62

    # invokes: Le/e/a/TabPreview309;->secure(Landroid/app/Activity;)Z
    invoke-static {v0}, Le/e/a/TabPreview309;->access$3(Landroid/app/Activity;)Z

    move-result v1

    if-nez v1, :cond_62

    iget-object v1, p0, Le/e/a/TabPreview309$Entry;->view:Ljava/lang/ref/WeakReference;

    invoke-virtual {v1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v1

    if-eqz v1, :cond_62

    invoke-virtual {v0}, Landroid/app/Activity;->getTaskId()I

    move-result v0

    invoke-virtual {p1}, Landroid/app/Activity;->getTaskId()I

    move-result p1

    if-ne v0, p1, :cond_62

    if-eqz p2, :cond_62

    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    move-result p1

    iget v0, p0, Le/e/a/TabPreview309$Entry;->width:I

    if-ne p1, v0, :cond_62

    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    move-result p1

    iget p2, p0, Le/e/a/TabPreview309$Entry;->height:I

    if-ne p1, p2, :cond_62

    invoke-virtual {p0, p3}, Le/e/a/TabPreview309$Entry;->route(Le/e/a/SavedTabs227$Tab;)Z

    move-result p1

    if-eqz p1, :cond_62

    iget-wide p1, p0, Le/e/a/TabPreview309$Entry;->epoch:J

    cmp-long p3, p1, p6

    if-nez p3, :cond_62

    iget-wide p1, p0, Le/e/a/TabPreview309$Entry;->networkEpoch:J

    cmp-long p3, p1, p8

    if-nez p3, :cond_62

    iget-wide p1, p0, Le/e/a/TabPreview309$Entry;->created:J

    cmp-long p3, p4, p1

    if-ltz p3, :cond_62

    sub-long/2addr p4, p1

    const-wide/32 p1, 0x1d4c0

    cmp-long p3, p4, p1

    if-gez p3, :cond_62

    const/4 p1, 0x1

    return p1

    :cond_62
    const/4 p1, 0x0

    return p1
.end method

.method route(Le/e/a/SavedTabs227$Tab;)Z
    .registers 4

    iget-object v0, p0, Le/e/a/TabPreview309$Entry;->model:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne v0, p1, :cond_34

    iget-object v0, p0, Le/e/a/TabPreview309$Entry;->url:Ljava/lang/String;

    iget-object v1, p1, Le/e/a/SavedTabs227$Tab;->url:Ljava/lang/String;

    invoke-static {v0, v1}, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_34

    iget-object v0, p0, Le/e/a/TabPreview309$Entry;->item:Ljava/lang/String;

    iget-object v1, p1, Le/e/a/SavedTabs227$Tab;->item:Ljava/lang/String;

    invoke-static {v0, v1}, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_34

    iget-object v0, p0, Le/e/a/TabPreview309$Entry;->screen:Ljava/lang/String;

    iget-object v1, p1, Le/e/a/SavedTabs227$Tab;->screen:Ljava/lang/String;

    invoke-static {v0, v1}, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_34

    iget v0, p0, Le/e/a/TabPreview309$Entry;->type:I

    iget v1, p1, Le/e/a/SavedTabs227$Tab;->type:I

    if-ne v0, v1, :cond_34

    iget v0, p0, Le/e/a/TabPreview309$Entry;->folder:I

    iget p1, p1, Le/e/a/SavedTabs227$Tab;->folder:I

    if-ne v0, p1, :cond_34

    const/4 p1, 0x1

    return p1

    :cond_34
    const/4 p1, 0x0

    return p1
.end method

.method unchanged(Landroid/app/Activity;Landroid/view/View;Le/e/a/SavedTabs227$Tab;JJJ)Z
    .registers 12

    iget-object v0, p0, Le/e/a/TabPreview309$Entry;->owner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    const/4 v1, 0x0

    if-ne v0, p1, :cond_55

    iget-object v0, p0, Le/e/a/TabPreview309$Entry;->view:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne v0, p2, :cond_55

    invoke-virtual/range {p0 .. p9}, Le/e/a/TabPreview309$Entry;->live(Landroid/app/Activity;Landroid/view/View;Le/e/a/SavedTabs227$Tab;JJJ)Z

    move-result p1

    if-eqz p1, :cond_55

    iget-wide p6, p0, Le/e/a/TabPreview309$Entry;->created:J

    sub-long/2addr p4, p6

    const-wide/16 p6, 0x10

    cmp-long p1, p4, p6

    if-gtz p1, :cond_55

    # invokes: Le/e/a/TabPreview309;->findList(Landroid/view/View;I)Landroid/widget/ListView;
    invoke-static {p2, v1}, Le/e/a/TabPreview309;->access$2(Landroid/view/View;I)Landroid/widget/ListView;

    move-result-object p1

    if-nez p1, :cond_28

    const/4 p3, 0x0

    goto :goto_2c

    :cond_28
    invoke-virtual {p1, v1}, Landroid/widget/ListView;->getChildAt(I)Landroid/view/View;

    move-result-object p3

    :goto_2c
    iget p4, p0, Le/e/a/TabPreview309$Entry;->first:I

    if-nez p1, :cond_32

    const/4 p5, 0x0

    goto :goto_36

    :cond_32
    invoke-virtual {p1}, Landroid/widget/ListView;->getFirstVisiblePosition()I

    move-result p5

    :goto_36
    if-ne p4, p5, :cond_55

    iget p4, p0, Le/e/a/TabPreview309$Entry;->top:I

    if-nez p3, :cond_41

    invoke-virtual {p2}, Landroid/view/View;->getScrollY()I

    move-result p2

    goto :goto_45

    :cond_41
    invoke-virtual {p3}, Landroid/view/View;->getTop()I

    move-result p2

    :goto_45
    if-ne p4, p2, :cond_55

    iget p2, p0, Le/e/a/TabPreview309$Entry;->count:I

    if-nez p1, :cond_4d

    const/4 p1, 0x0

    goto :goto_51

    :cond_4d
    invoke-virtual {p1}, Landroid/widget/ListView;->getCount()I

    move-result p1

    :goto_51
    if-ne p2, p1, :cond_55

    const/4 p1, 0x1

    return p1

    :cond_55
    return v1
.end method
