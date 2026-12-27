.class public final Le/e/a/SharedThumbnail319;
.super Landroid/view/animation/Animation;
.source "SharedThumbnail319.java"

# interfaces
.implements Landroid/view/View$OnAttachStateChangeListener;


# static fields
.field private static final THUMB:I = 0x7f0801b2

.field private static pending:Le/e/a/SharedThumbnail319;


# instance fields
.field private final adapterAtCapture:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Le/e/a/b0;",
            ">;"
        }
    .end annotation
.end field

.field private final bitmap:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Landroid/graphics/Bitmap;",
            ">;"
        }
    .end annotation
.end field

.field private final created:J

.field private final data:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Ljava/lang/Object;",
            ">;"
        }
    .end annotation
.end field

.field private dx:F

.field private dy:F

.field private final generation:I

.field private final host:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Le/e/a/MultiTabs227$Host;",
            ">;"
        }
    .end annotation
.end field

.field private final id:Ljava/lang/String;

.field private final key:Ljava/lang/String;

.field private final pixels:I

.field private retired:Z

.field private final row:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Landroid/view/View;",
            ">;"
        }
    .end annotation
.end field

.field private scale:F

.field private final sh:I

.field private final source:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Landroid/widget/ImageView;",
            ">;"
        }
    .end annotation
.end field

.field private final sourceIndex:I

.field private final sw:I

.field private final sx:I

.field private final sy:I

.field private target:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Landroid/widget/ImageView;",
            ">;"
        }
    .end annotation
.end field

.field private targetTab:Ljava/lang/String;


# direct methods
.method private constructor <init>(Le/e/a/MultiTabs227$Host;Landroid/widget/ImageView;Landroid/view/View;Landroid/graphics/Bitmap;Ljava/lang/Object;Le/e/a/b0;ILjava/lang/String;Ljava/lang/String;Landroid/graphics/Rect;I)V
    .registers 13

    .line 42
    invoke-direct {p0}, Landroid/view/animation/Animation;-><init>()V

    .line 44
    new-instance v0, Ljava/lang/ref/WeakReference;

    invoke-direct {v0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object v0, p0, Le/e/a/SharedThumbnail319;->host:Ljava/lang/ref/WeakReference;

    new-instance p1, Ljava/lang/ref/WeakReference;

    invoke-direct {p1, p2}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Le/e/a/SharedThumbnail319;->source:Ljava/lang/ref/WeakReference;

    new-instance p1, Ljava/lang/ref/WeakReference;

    invoke-direct {p1, p3}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Le/e/a/SharedThumbnail319;->row:Ljava/lang/ref/WeakReference;

    .line 45
    new-instance p1, Ljava/lang/ref/WeakReference;

    invoke-direct {p1, p4}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Le/e/a/SharedThumbnail319;->bitmap:Ljava/lang/ref/WeakReference;

    new-instance p1, Ljava/lang/ref/WeakReference;

    invoke-direct {p1, p5}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Le/e/a/SharedThumbnail319;->data:Ljava/lang/ref/WeakReference;

    new-instance p1, Ljava/lang/ref/WeakReference;

    invoke-direct {p1, p6}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Le/e/a/SharedThumbnail319;->adapterAtCapture:Ljava/lang/ref/WeakReference;

    iput p7, p0, Le/e/a/SharedThumbnail319;->sourceIndex:I

    invoke-virtual {p4}, Landroid/graphics/Bitmap;->getGenerationId()I

    move-result p1

    iput p1, p0, Le/e/a/SharedThumbnail319;->pixels:I

    iput-object p8, p0, Le/e/a/SharedThumbnail319;->key:Ljava/lang/String;

    iput-object p9, p0, Le/e/a/SharedThumbnail319;->id:Ljava/lang/String;

    .line 46
    invoke-virtual {p10}, Landroid/graphics/Rect;->centerX()I

    move-result p1

    iput p1, p0, Le/e/a/SharedThumbnail319;->sx:I

    invoke-virtual {p10}, Landroid/graphics/Rect;->centerY()I

    move-result p1

    iput p1, p0, Le/e/a/SharedThumbnail319;->sy:I

    invoke-virtual {p10}, Landroid/graphics/Rect;->width()I

    move-result p1

    iput p1, p0, Le/e/a/SharedThumbnail319;->sw:I

    invoke-virtual {p10}, Landroid/graphics/Rect;->height()I

    move-result p1

    iput p1, p0, Le/e/a/SharedThumbnail319;->sh:I

    iput p11, p0, Le/e/a/SharedThumbnail319;->generation:I

    .line 47
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide p1

    iput-wide p1, p0, Le/e/a/SharedThumbnail319;->created:J

    .line 48
    return-void
.end method

.method private static actual(Landroid/widget/ImageView;)Landroid/graphics/Bitmap;
    .registers 2

    .line 50
    invoke-virtual {p0}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object p0

    .line 51
    instance-of v0, p0, Landroid/graphics/drawable/BitmapDrawable;

    if-eqz v0, :cond_f

    check-cast p0, Landroid/graphics/drawable/BitmapDrawable;

    invoke-virtual {p0}, Landroid/graphics/drawable/BitmapDrawable;->getBitmap()Landroid/graphics/Bitmap;

    move-result-object p0

    goto :goto_10

    :cond_f
    const/4 p0, 0x0

    :goto_10
    return-object p0
.end method

.method private static allowed(Landroid/app/Activity;)Z
    .registers 2

    .line 61
    if-eqz p0, :cond_26

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v0

    if-nez v0, :cond_26

    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z

    move-result v0

    if-nez v0, :cond_26

    .line 62
    sget-object v0, Le/e/a/TabRoutes228;->foreground:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne v0, p0, :cond_26

    .line 63
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object p0

    invoke-virtual {p0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object p0

    iget p0, p0, Landroid/view/WindowManager$LayoutParams;->flags:I

    and-int/lit16 p0, p0, 0x2000

    if-nez p0, :cond_26

    .line 61
    const/4 p0, 0x1

    return p0

    :cond_26
    const/4 p0, 0x0

    return p0
.end method

.method private static bounds(Landroid/view/View;)Landroid/graphics/Rect;
    .registers 4

    .line 66
    new-instance v0, Landroid/graphics/Rect;

    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 67
    invoke-virtual {p0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v1

    if-eqz v1, :cond_38

    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    move-result v1

    if-eqz v1, :cond_38

    invoke-virtual {p0, v0}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    move-result v1

    if-eqz v1, :cond_38

    .line 68
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    move-result v1

    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result v2

    if-ne v1, v2, :cond_38

    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    move-result v1

    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result p0

    if-ne v1, p0, :cond_38

    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    move-result p0

    if-lez p0, :cond_38

    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    move-result p0

    if-lez p0, :cond_38

    .line 69
    return-object v0

    .line 68
    :cond_38
    const/4 p0, 0x0

    return-object p0
.end method

.method static cancel(Le/e/a/MultiTabs227$Host;)V
    .registers 2

    .line 72
    sget-object v0, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    if-eqz v0, :cond_11

    sget-object v0, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    iget-object v0, v0, Le/e/a/SharedThumbnail319;->host:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne v0, p0, :cond_11

    const/4 p0, 0x0

    sput-object p0, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    .line 73
    :cond_11
    return-void
.end method

.method static capture(Le/e/a/MultiTabs227$Host;Le/e/a/VideoTabInlineController248$Request;)V
    .registers 20

    .line 75
    move-object/from16 v1, p0

    move-object/from16 v12, p1

    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    move-result-object v0

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v2

    if-eq v0, v2, :cond_f

    return-void

    .line 76
    :cond_f
    const/4 v13, 0x0

    sput-object v13, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    .line 78
    if-eqz v12, :cond_17a

    :try_start_14
    iget-boolean v0, v12, Le/e/a/VideoTabInlineController248$Request;->create:Z

    if-eqz v0, :cond_17a

    iget-boolean v0, v12, Le/e/a/VideoTabInlineController248$Request;->selectionOnly:Z

    if-nez v0, :cond_17a

    iget v0, v12, Le/e/a/VideoTabInlineController248$Request;->page:I

    const/4 v2, 0x1

    if-ne v0, v2, :cond_17a

    iget-boolean v0, v12, Le/e/a/VideoTabInlineController248$Request;->full:Z

    if-nez v0, :cond_17a

    .line 79
    iget-object v0, v1, Le/e/a/MultiTabs227$Host;->body:Landroid/view/View;

    if-eqz v0, :cond_17a

    iget-object v0, v1, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v0}, Le/e/a/SharedThumbnail319;->allowed(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_17a

    iget-object v0, v1, Le/e/a/MultiTabs227$Host;->body:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    move-result v0

    if-eqz v0, :cond_17a

    .line 80
    iget-object v0, v1, Le/e/a/MultiTabs227$Host;->body:Landroid/view/View;

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result v0

    if-nez v0, :cond_43

    goto/16 :goto_17a

    .line 82
    :cond_43
    const/16 v0, 0x50

    filled-new-array {v0}, [I

    move-result-object v0

    .line 83
    iget-object v2, v1, Le/e/a/MultiTabs227$Host;->body:Landroid/view/View;

    invoke-static {v2, v0}, Le/e/a/SharedThumbnail319;->find(Landroid/view/View;[I)Landroid/widget/ListView;

    move-result-object v14

    .line 84
    if-eqz v14, :cond_173

    const/4 v2, 0x0

    aget v0, v0, v2

    if-ltz v0, :cond_173

    invoke-virtual {v14}, Landroid/widget/ListView;->getAdapter()Landroid/widget/ListAdapter;

    move-result-object v0

    instance-of v0, v0, Le/e/a/b0;

    if-eqz v0, :cond_173

    .line 85
    invoke-virtual {v14}, Landroid/widget/ListView;->getAdapter()Landroid/widget/ListAdapter;

    move-result-object v0

    move-object v6, v0

    check-cast v6, Le/e/a/b0;

    .line 86
    iget-object v0, v6, Le/e/a/b0;->d:Landroid/app/Activity;

    iget-object v3, v1, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    if-ne v0, v3, :cond_172

    iget-object v0, v6, Le/e/a/b0;->b:Ljava/util/ArrayList;

    if-eqz v0, :cond_172

    .line 87
    invoke-virtual {v14}, Landroid/widget/ListView;->getFirstVisiblePosition()I

    move-result v15

    .line 88
    move v0, v2

    :goto_74
    invoke-virtual {v14}, Landroid/widget/ListView;->getChildCount()I

    move-result v2

    if-ge v0, v2, :cond_179

    const/16 v2, 0x28

    if-lt v0, v2, :cond_80

    .line 109
    goto/16 :goto_179

    .line 89
    :cond_80
    invoke-virtual {v14, v0}, Landroid/widget/ListView;->getChildAt(I)Landroid/view/View;

    move-result-object v3

    add-int v7, v15, v0

    .line 90
    if-eqz v3, :cond_16a

    iget-object v2, v12, Le/e/a/VideoTabInlineController248$Request;->id:Ljava/lang/String;

    invoke-virtual {v3}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object v4

    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_16a

    if-ltz v7, :cond_16a

    iget-object v2, v6, Le/e/a/b0;->b:Ljava/util/ArrayList;

    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    move-result v2

    if-lt v7, v2, :cond_a2

    move/from16 v16, v0

    goto/16 :goto_16c

    .line 91
    :cond_a2
    iget-object v2, v6, Le/e/a/b0;->b:Ljava/util/ArrayList;

    invoke-virtual {v2, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    .line 92
    instance-of v2, v5, Le/e/a/x1;

    if-nez v2, :cond_b0

    move/from16 v16, v0

    goto/16 :goto_16c

    .line 93
    :cond_b0
    move-object v2, v5

    check-cast v2, Le/e/a/x1;

    const-string v4, "videourl"

    invoke-virtual {v2, v4}, Le/e/a/x1;->a(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v2

    move-object v4, v5

    check-cast v4, Le/e/a/x1;

    const-string v8, "thumbnail"

    invoke-virtual {v4, v8}, Le/e/a/x1;->a(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v4

    .line 94
    instance-of v8, v4, Ljava/lang/String;

    if-eqz v8, :cond_167

    instance-of v8, v2, Ljava/lang/String;

    if-eqz v8, :cond_167

    .line 95
    iget-object v8, v12, Le/e/a/VideoTabInlineController248$Request;->id:Ljava/lang/String;

    check-cast v2, Ljava/lang/String;

    invoke-static {v2}, Le/e/a/VideoRows191;->listRowVideoId256(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v8, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_164

    move-object v2, v4

    check-cast v2, Ljava/lang/String;

    invoke-static {v2}, Le/e/a/SharedThumbnail319;->safeKey(Ljava/lang/String;)Z

    move-result v2

    if-nez v2, :cond_e5

    move/from16 v16, v0

    goto/16 :goto_16c

    .line 96
    :cond_e5
    const v2, 0x7f0801b2

    invoke-virtual {v3, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v2

    .line 97
    instance-of v8, v2, Landroid/widget/ImageView;

    if-nez v8, :cond_f4

    move/from16 v16, v0

    goto/16 :goto_16c

    .line 98
    :cond_f4
    check-cast v2, Landroid/widget/ImageView;

    .line 99
    invoke-static {v2}, Le/e/a/SharedThumbnail319;->actual(Landroid/widget/ImageView;)Landroid/graphics/Bitmap;

    move-result-object v8

    .line 102
    const-string v9, ""

    invoke-virtual {v2}, Landroid/widget/ImageView;->getTag()Ljava/lang/Object;

    move-result-object v10

    invoke-virtual {v9, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_161

    sget-object v9, Le/e/a/y0;->i:Ljava/util/HashMap;

    invoke-virtual {v9, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v9

    if-ne v9, v2, :cond_161

    if-eqz v8, :cond_161

    invoke-virtual {v8}, Landroid/graphics/Bitmap;->isMutable()Z

    move-result v9

    if-nez v9, :cond_161

    invoke-virtual {v8}, Landroid/graphics/Bitmap;->isRecycled()Z

    move-result v9

    if-nez v9, :cond_161

    .line 103
    sget-object v9, Le/e/a/y0;->f:Le/e/a/y0$a;

    invoke-virtual {v9, v4}, Ld/e/f;->a(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v9

    if-eq v9, v8, :cond_127

    move/from16 v16, v0

    goto :goto_16c

    .line 104
    :cond_127
    invoke-static {v2}, Le/e/a/SharedThumbnail319;->bounds(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object v10

    .line 105
    if-eqz v10, :cond_15e

    invoke-virtual {v2}, Landroid/widget/ImageView;->getAnimation()Landroid/view/animation/Animation;

    move-result-object v9

    if-eqz v9, :cond_140

    invoke-virtual {v2}, Landroid/widget/ImageView;->getAnimation()Landroid/view/animation/Animation;

    move-result-object v9

    invoke-virtual {v9}, Landroid/view/animation/Animation;->hasEnded()Z

    move-result v9

    if-nez v9, :cond_140

    move/from16 v16, v0

    goto :goto_16c

    .line 106
    :cond_140
    sget-object v9, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    if-eqz v9, :cond_147

    sput-object v13, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    return-void

    .line 107
    :cond_147
    move v9, v0

    new-instance v0, Le/e/a/SharedThumbnail319;

    check-cast v4, Ljava/lang/String;

    move v11, v9

    iget-object v9, v12, Le/e/a/VideoTabInlineController248$Request;->id:Ljava/lang/String;

    move/from16 v16, v11

    iget v11, v12, Le/e/a/VideoTabInlineController248$Request;->generation:I

    move-object/from16 v17, v8

    move-object v8, v4

    move-object/from16 v4, v17

    invoke-direct/range {v0 .. v11}, Le/e/a/SharedThumbnail319;-><init>(Le/e/a/MultiTabs227$Host;Landroid/widget/ImageView;Landroid/view/View;Landroid/graphics/Bitmap;Ljava/lang/Object;Le/e/a/b0;ILjava/lang/String;Ljava/lang/String;Landroid/graphics/Rect;I)V

    sput-object v0, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;
    :try_end_15d
    .catch Ljava/lang/RuntimeException; {:try_start_14 .. :try_end_15d} :catch_176
    .catch Ljava/lang/LinkageError; {:try_start_14 .. :try_end_15d} :catch_174

    goto :goto_16c

    .line 105
    :cond_15e
    move/from16 v16, v0

    goto :goto_16c

    .line 102
    :cond_161
    move/from16 v16, v0

    goto :goto_16c

    .line 95
    :cond_164
    move/from16 v16, v0

    goto :goto_16c

    .line 94
    :cond_167
    move/from16 v16, v0

    goto :goto_16c

    .line 90
    :cond_16a
    move/from16 v16, v0

    .line 88
    :goto_16c
    add-int/lit8 v0, v16, 0x1

    move-object/from16 v1, p0

    goto/16 :goto_74

    .line 86
    :cond_172
    return-void

    .line 84
    :cond_173
    return-void

    .line 109
    :catch_174
    move-exception v0

    goto :goto_177

    :catch_176
    move-exception v0

    :goto_177
    sput-object v13, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    .line 110
    :cond_179
    :goto_179
    return-void

    .line 80
    :cond_17a
    :goto_17a
    return-void
.end method

.method private static find(Landroid/view/View;[I)Landroid/widget/ListView;
    .registers 7

    .line 112
    const/4 v0, 0x0

    aget v1, p1, v0

    add-int/lit8 v1, v1, -0x1

    aput v1, p1, v0

    const/4 v2, 0x0

    if-ltz v1, :cond_40

    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    move-result v1

    if-eqz v1, :cond_40

    .line 113
    instance-of v1, p0, Landroid/widget/ListView;

    if-eqz v1, :cond_17

    check-cast p0, Landroid/widget/ListView;

    return-object p0

    .line 114
    :cond_17
    instance-of v1, p0, Landroid/view/ViewGroup;

    if-nez v1, :cond_1c

    return-object v2

    .line 115
    :cond_1c
    check-cast p0, Landroid/view/ViewGroup;

    .line 116
    nop

    .line 117
    move v1, v0

    move-object v3, v2

    :goto_21
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v4

    if-ge v1, v4, :cond_3f

    aget v4, p1, v0

    if-ltz v4, :cond_3f

    .line 118
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v4

    invoke-static {v4, p1}, Le/e/a/SharedThumbnail319;->find(Landroid/view/View;[I)Landroid/widget/ListView;

    move-result-object v4

    .line 119
    if-eqz v4, :cond_3c

    if-eqz v3, :cond_3b

    const/4 p0, -0x1

    aput p0, p1, v0

    return-object v2

    :cond_3b
    move-object v3, v4

    .line 117
    :cond_3c
    add-int/lit8 v1, v1, 0x1

    goto :goto_21

    .line 121
    :cond_3f
    return-object v3

    .line 112
    :cond_40
    return-object v2
.end method

.method public static loaded(Lcom/sauzask/nicoid/NicoidVideoInfoFragment;Landroid/widget/ImageView;Landroid/graphics/Bitmap;Ljava/lang/String;)V
    .registers 15

    .line 125
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    move-result-object v0

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    if-eq v0, v1, :cond_b

    return-void

    .line 126
    :cond_b
    sget-object v0, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    .line 127
    if-eqz v0, :cond_218

    if-eqz p0, :cond_218

    if-eqz p1, :cond_218

    invoke-virtual {p1}, Landroid/widget/ImageView;->getId()I

    move-result v1

    const v2, 0x7f0801b2

    if-ne v1, v2, :cond_218

    .line 129
    const/4 v1, 0x0

    :try_start_1d
    iget-object v3, v0, Le/e/a/SharedThumbnail319;->host:Ljava/lang/ref/WeakReference;

    invoke-virtual {v3}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Le/e/a/MultiTabs227$Host;

    .line 130
    if-eqz v3, :cond_20e

    iget-object v4, v3, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    iget-object v5, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment;->b0:Landroid/app/Activity;

    if-ne v4, v5, :cond_20e

    iget v4, v3, Le/e/a/MultiTabs227$Host;->generation:I

    iget v5, v0, Le/e/a/SharedThumbnail319;->generation:I

    if-ne v4, v5, :cond_20e

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v4

    iget-wide v6, v0, Le/e/a/SharedThumbnail319;->created:J

    sub-long/2addr v4, v6

    const-wide/16 v6, 0x320

    cmp-long v4, v4, v6

    if-gtz v4, :cond_20e

    .line 131
    iget-object v4, v3, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    iget-object v5, v0, Le/e/a/SharedThumbnail319;->id:Ljava/lang/String;

    iget v6, v0, Le/e/a/SharedThumbnail319;->generation:I

    invoke-static {v4, p0, v5, v6, p1}, Le/e/a/VideoTabInlineController248;->thumbnailOwner319(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/String;ILandroid/view/View;)Z

    move-result v4

    if-nez v4, :cond_4d

    return-void

    .line 132
    :cond_4d
    sput-object v1, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;

    .line 133
    iget-object v4, v0, Le/e/a/SharedThumbnail319;->source:Ljava/lang/ref/WeakReference;

    invoke-virtual {v4}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/widget/ImageView;

    iget-object v5, v0, Le/e/a/SharedThumbnail319;->row:Ljava/lang/ref/WeakReference;

    invoke-virtual {v5}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Landroid/view/View;

    iget-object v6, v0, Le/e/a/SharedThumbnail319;->bitmap:Ljava/lang/ref/WeakReference;

    invoke-virtual {v6}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Landroid/graphics/Bitmap;

    .line 134
    iget-object v7, v0, Le/e/a/SharedThumbnail319;->data:Ljava/lang/ref/WeakReference;

    invoke-virtual {v7}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v7

    iget-object v8, v0, Le/e/a/SharedThumbnail319;->adapterAtCapture:Ljava/lang/ref/WeakReference;

    invoke-virtual {v8}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Le/e/a/b0;

    .line 135
    if-eqz v4, :cond_20d

    if-eqz v5, :cond_20d

    if-eqz v6, :cond_20d

    if-eqz v7, :cond_20d

    if-eqz v8, :cond_20d

    iget-object v9, v8, Le/e/a/b0;->b:Ljava/util/ArrayList;

    if-eqz v9, :cond_20d

    .line 136
    iget v9, v0, Le/e/a/SharedThumbnail319;->sourceIndex:I

    iget-object v10, v8, Le/e/a/b0;->b:Ljava/util/ArrayList;

    invoke-virtual {v10}, Ljava/util/ArrayList;->size()I

    move-result v10

    if-ge v9, v10, :cond_20d

    iget-object v8, v8, Le/e/a/b0;->b:Ljava/util/ArrayList;

    iget v9, v0, Le/e/a/SharedThumbnail319;->sourceIndex:I

    invoke-virtual {v8, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v8

    if-ne v8, v7, :cond_20d

    invoke-virtual {v6}, Landroid/graphics/Bitmap;->isRecycled()Z

    move-result v8

    if-nez v8, :cond_20d

    invoke-virtual {v6}, Landroid/graphics/Bitmap;->isMutable()Z

    move-result v8

    if-nez v8, :cond_20d

    .line 137
    iget v8, v0, Le/e/a/SharedThumbnail319;->pixels:I

    invoke-virtual {v6}, Landroid/graphics/Bitmap;->getGenerationId()I

    move-result v9

    if-ne v8, v9, :cond_20d

    if-ne p2, v6, :cond_20d

    invoke-static {v4}, Le/e/a/SharedThumbnail319;->actual(Landroid/widget/ImageView;)Landroid/graphics/Bitmap;

    move-result-object p2

    if-ne p2, v6, :cond_20d

    invoke-static {p1}, Le/e/a/SharedThumbnail319;->actual(Landroid/widget/ImageView;)Landroid/graphics/Bitmap;

    move-result-object p2

    if-ne p2, v6, :cond_20d

    .line 138
    iget-object p2, v0, Le/e/a/SharedThumbnail319;->key:Ljava/lang/String;

    invoke-virtual {p2, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-eqz p2, :cond_20d

    iget-object p2, v0, Le/e/a/SharedThumbnail319;->key:Ljava/lang/String;

    invoke-virtual {p1}, Landroid/widget/ImageView;->getTag()Ljava/lang/Object;

    move-result-object p3

    invoke-virtual {p2, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-eqz p2, :cond_20d

    sget-object p2, Le/e/a/y0;->f:Le/e/a/y0$a;

    iget-object p3, v0, Le/e/a/SharedThumbnail319;->key:Ljava/lang/String;

    invoke-virtual {p2, p3}, Ld/e/f;->a(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p2

    if-ne p2, v6, :cond_20d

    .line 139
    sget-object p2, Le/e/a/y0;->i:Ljava/util/HashMap;

    iget-object p3, v0, Le/e/a/SharedThumbnail319;->key:Ljava/lang/String;

    invoke-virtual {p2, p3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p2

    if-ne p2, v4, :cond_20d

    invoke-virtual {v5, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p2

    if-ne p2, v4, :cond_20d

    const-string p2, ""

    invoke-virtual {v4}, Landroid/widget/ImageView;->getTag()Ljava/lang/Object;

    move-result-object p3

    invoke-virtual {p2, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-eqz p2, :cond_20d

    iget-object p2, v0, Le/e/a/SharedThumbnail319;->id:Ljava/lang/String;

    invoke-virtual {v5}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object p3

    invoke-virtual {p2, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-eqz p2, :cond_20d

    .line 140
    iget-object p2, v0, Le/e/a/SharedThumbnail319;->id:Ljava/lang/String;

    iget-object p3, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment;->i0:Landroid/os/Bundle;

    const-string v2, "videoId"

    invoke-virtual {p3, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p3

    invoke-virtual {p2, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-eqz p2, :cond_20d

    iget-object p2, v0, Le/e/a/SharedThumbnail319;->key:Ljava/lang/String;

    iget-object p0, p0, Lcom/sauzask/nicoid/NicoidVideoInfoFragment;->i0:Landroid/os/Bundle;

    const-string p3, "thumbImage"

    invoke-virtual {p0, p3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p2, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_20d

    .line 141
    instance-of p0, v7, Le/e/a/x1;

    if-eqz p0, :cond_20d

    iget-object p0, v0, Le/e/a/SharedThumbnail319;->key:Ljava/lang/String;

    move-object p2, v7

    check-cast p2, Le/e/a/x1;

    const-string p3, "thumbnail"

    invoke-virtual {p2, p3}, Le/e/a/x1;->a(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p2

    invoke-virtual {p0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_20d

    .line 142
    iget-object p0, v0, Le/e/a/SharedThumbnail319;->id:Ljava/lang/String;

    check-cast v7, Le/e/a/x1;

    const-string p2, "videourl"

    invoke-virtual {v7, p2}, Le/e/a/x1;->a(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Ljava/lang/String;

    invoke-static {p2}, Le/e/a/VideoRows191;->listRowVideoId256(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_20d

    iget-object p0, v3, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {p0}, Le/e/a/SharedThumbnail319;->allowed(Landroid/app/Activity;)Z

    move-result p0

    if-eqz p0, :cond_20d

    .line 143
    iget-object p0, v3, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-virtual {p0}, Landroid/app/Activity;->hasWindowFocus()Z

    move-result p0

    if-eqz p0, :cond_20d

    invoke-static {p1}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result p0

    if-eqz p0, :cond_20d

    .line 144
    invoke-virtual {p1}, Landroid/widget/ImageView;->getAnimation()Landroid/view/animation/Animation;

    move-result-object p0

    if-eqz p0, :cond_172

    invoke-virtual {p1}, Landroid/widget/ImageView;->getAnimation()Landroid/view/animation/Animation;

    move-result-object p0

    invoke-virtual {p0}, Landroid/view/animation/Animation;->hasEnded()Z

    move-result p0

    if-nez p0, :cond_172

    goto/16 :goto_20d

    .line 145
    :cond_172
    invoke-static {p1}, Le/e/a/SharedThumbnail319;->bounds(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object p0

    .line 146
    if-nez p0, :cond_179

    return-void

    .line 149
    :cond_179
    invoke-virtual {p1}, Landroid/widget/ImageView;->getResources()Landroid/content/res/Resources;

    move-result-object p2

    invoke-virtual {p2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object p2

    iget p2, p2, Landroid/util/DisplayMetrics;->density:F

    const/high16 p3, 0x41000000    # 8.0f

    mul-float/2addr p2, p3

    .line 150
    iget p3, v0, Le/e/a/SharedThumbnail319;->sw:I

    int-to-float p3, p3

    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    move-result v2

    int-to-float v2, v2

    div-float/2addr p3, v2

    iget v2, v0, Le/e/a/SharedThumbnail319;->sh:I

    int-to-float v2, v2

    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    move-result v4

    int-to-float v4, v4

    div-float/2addr v2, v4

    invoke-static {p3, v2}, Ljava/lang/Math;->min(FF)F

    move-result p3

    const/high16 v2, 0x3f800000    # 1.0f

    invoke-static {v2, p3}, Ljava/lang/Math;->min(FF)F

    move-result p3

    const v4, 0x3f666666    # 0.9f

    invoke-static {v4, p3}, Ljava/lang/Math;->max(FF)F

    move-result p3

    iput p3, v0, Le/e/a/SharedThumbnail319;->scale:F

    .line 151
    neg-float p3, p2

    iget v4, v0, Le/e/a/SharedThumbnail319;->sx:I

    invoke-virtual {p0}, Landroid/graphics/Rect;->centerX()I

    move-result v5

    sub-int/2addr v4, v5

    int-to-float v4, v4

    invoke-static {p2, v4}, Ljava/lang/Math;->min(FF)F

    move-result v4

    invoke-static {p3, v4}, Ljava/lang/Math;->max(FF)F

    move-result v4

    iput v4, v0, Le/e/a/SharedThumbnail319;->dx:F

    .line 152
    iget v4, v0, Le/e/a/SharedThumbnail319;->sy:I

    invoke-virtual {p0}, Landroid/graphics/Rect;->centerY()I

    move-result p0

    sub-int/2addr v4, p0

    int-to-float p0, v4

    invoke-static {p2, p0}, Ljava/lang/Math;->min(FF)F

    move-result p0

    invoke-static {p3, p0}, Ljava/lang/Math;->max(FF)F

    move-result p0

    iput p0, v0, Le/e/a/SharedThumbnail319;->dy:F

    .line 153
    new-instance p0, Ljava/lang/ref/WeakReference;

    invoke-direct {p0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object p0, v0, Le/e/a/SharedThumbnail319;->target:Ljava/lang/ref/WeakReference;

    iget-object p0, v3, Le/e/a/MultiTabs227$Host;->currentId:Ljava/lang/String;

    iput-object p0, v0, Le/e/a/SharedThumbnail319;->targetTab:Ljava/lang/String;

    .line 154
    iget p0, v0, Le/e/a/SharedThumbnail319;->scale:F

    cmpl-float p0, p0, v2

    if-nez p0, :cond_1ef

    iget p0, v0, Le/e/a/SharedThumbnail319;->dx:F

    const/4 p2, 0x0

    cmpl-float p0, p0, p2

    if-nez p0, :cond_1ef

    iget p0, v0, Le/e/a/SharedThumbnail319;->dy:F

    cmpl-float p0, p0, p2

    if-nez p0, :cond_1ef

    return-void

    .line 155
    :cond_1ef
    const-wide/16 p2, 0x8c

    invoke-static {p1, p2, p3}, Le/e/a/ExpressiveMotion264;->duration(Landroid/view/View;J)J

    move-result-wide p2

    invoke-virtual {v0, p2, p3}, Le/e/a/SharedThumbnail319;->setDuration(J)V

    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastSpatial()Landroid/view/animation/Interpolator;

    move-result-object p0

    invoke-virtual {v0, p0}, Le/e/a/SharedThumbnail319;->setInterpolator(Landroid/view/animation/Interpolator;)V

    .line 156
    const/4 p0, 0x0

    invoke-virtual {v0, p0}, Le/e/a/SharedThumbnail319;->setFillAfter(Z)V

    invoke-virtual {v0, p0}, Le/e/a/SharedThumbnail319;->setFillEnabled(Z)V

    .line 157
    invoke-virtual {p1, v0}, Landroid/widget/ImageView;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 158
    invoke-virtual {p1, v0}, Landroid/widget/ImageView;->startAnimation(Landroid/view/animation/Animation;)V

    .line 159
    goto :goto_217

    .line 144
    :cond_20d
    :goto_20d
    return-void

    .line 130
    :cond_20e
    sput-object v1, Le/e/a/SharedThumbnail319;->pending:Le/e/a/SharedThumbnail319;
    :try_end_210
    .catch Ljava/lang/RuntimeException; {:try_start_1d .. :try_end_210} :catch_213
    .catch Ljava/lang/LinkageError; {:try_start_1d .. :try_end_210} :catch_211

    return-void

    .line 159
    :catch_211
    move-exception p0

    goto :goto_214

    :catch_213
    move-exception p0

    :goto_214
    invoke-direct {v0, v1}, Le/e/a/SharedThumbnail319;->retire(Landroid/widget/ImageView;)V

    .line 160
    :goto_217
    return-void

    .line 127
    :cond_218
    return-void
.end method

.method private retire(Landroid/widget/ImageView;)V
    .registers 3

    .line 162
    const/4 v0, 0x1

    iput-boolean v0, p0, Le/e/a/SharedThumbnail319;->retired:Z

    .line 163
    if-nez p1, :cond_11

    iget-object v0, p0, Le/e/a/SharedThumbnail319;->target:Ljava/lang/ref/WeakReference;

    if-eqz v0, :cond_11

    iget-object p1, p0, Le/e/a/SharedThumbnail319;->target:Ljava/lang/ref/WeakReference;

    invoke-virtual {p1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Landroid/widget/ImageView;

    .line 164
    :cond_11
    if-eqz p1, :cond_16

    invoke-virtual {p1, p0}, Landroid/widget/ImageView;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 165
    :cond_16
    invoke-virtual {p0}, Le/e/a/SharedThumbnail319;->cancel()V

    .line 166
    return-void
.end method

.method private static safeKey(Ljava/lang/String;)Z
    .registers 5

    .line 54
    const/4 v0, 0x0

    if-eqz p0, :cond_52

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    const/16 v2, 0x200

    if-gt v1, v2, :cond_52

    .line 55
    invoke-static {p0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object p0

    invoke-virtual {p0}, Landroid/net/Uri;->getHost()Ljava/lang/String;

    move-result-object v1

    .line 56
    const-string v2, "https"

    invoke-virtual {p0}, Landroid/net/Uri;->getScheme()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_51

    invoke-virtual {p0}, Landroid/net/Uri;->getUserInfo()Ljava/lang/String;

    move-result-object v2

    if-nez v2, :cond_51

    invoke-virtual {p0}, Landroid/net/Uri;->getPort()I

    move-result v2

    const/4 v3, -0x1

    if-ne v2, v3, :cond_51

    .line 57
    const-string v2, "nicovideo.cdn.nimg.jp"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_3d

    const-string v2, "tn.smilevideo.jp"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_3d

    goto :goto_51

    .line 58
    :cond_3d
    invoke-virtual {p0}, Landroid/net/Uri;->getQuery()Ljava/lang/String;

    move-result-object v1

    if-nez v1, :cond_51

    invoke-virtual {p0}, Landroid/net/Uri;->getFragment()Ljava/lang/String;

    move-result-object v1

    if-nez v1, :cond_51

    invoke-virtual {p0}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    move-result-object p0

    if-eqz p0, :cond_51

    .line 56
    const/4 p0, 0x1

    return p0

    :cond_51
    :goto_51
    return v0

    .line 54
    :cond_52
    return v0
.end method


# virtual methods
.method protected applyTransformation(FLandroid/view/animation/Transformation;)V
    .registers 8

    .line 181
    iget-object v0, p0, Le/e/a/SharedThumbnail319;->target:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/widget/ImageView;

    if-nez v0, :cond_b

    return-void

    .line 182
    :cond_b
    const/high16 v1, 0x3f800000    # 1.0f

    sub-float p1, v1, p1

    invoke-static {v1, p1}, Ljava/lang/Math;->min(FF)F

    move-result p1

    const/4 v2, 0x0

    invoke-static {v2, p1}, Ljava/lang/Math;->max(FF)F

    move-result p1

    .line 183
    iget v2, p0, Le/e/a/SharedThumbnail319;->scale:F

    sub-float v2, v1, v2

    mul-float/2addr v2, p1

    sub-float/2addr v1, v2

    .line 184
    invoke-virtual {p2}, Landroid/view/animation/Transformation;->getMatrix()Landroid/graphics/Matrix;

    move-result-object v2

    invoke-virtual {v0}, Landroid/widget/ImageView;->getWidth()I

    move-result v3

    int-to-float v3, v3

    const/high16 v4, 0x3f000000    # 0.5f

    mul-float/2addr v3, v4

    invoke-virtual {v0}, Landroid/widget/ImageView;->getHeight()I

    move-result v0

    int-to-float v0, v0

    mul-float/2addr v0, v4

    invoke-virtual {v2, v1, v1, v3, v0}, Landroid/graphics/Matrix;->setScale(FFFF)V

    .line 185
    invoke-virtual {p2}, Landroid/view/animation/Transformation;->getMatrix()Landroid/graphics/Matrix;

    move-result-object p2

    iget v0, p0, Le/e/a/SharedThumbnail319;->dx:F

    mul-float/2addr v0, p1

    iget v1, p0, Le/e/a/SharedThumbnail319;->dy:F

    mul-float/2addr v1, p1

    invoke-virtual {p2, v0, v1}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 186
    return-void
.end method

.method public getTransformation(JLandroid/view/animation/Transformation;)Z
    .registers 9

    .line 168
    iget-object v0, p0, Le/e/a/SharedThumbnail319;->target:Ljava/lang/ref/WeakReference;

    if-nez v0, :cond_6

    const/4 v0, 0x0

    goto :goto_e

    :cond_6
    iget-object v0, p0, Le/e/a/SharedThumbnail319;->target:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/widget/ImageView;

    .line 169
    :goto_e
    iget-object v1, p0, Le/e/a/SharedThumbnail319;->host:Ljava/lang/ref/WeakReference;

    invoke-virtual {v1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Le/e/a/MultiTabs227$Host;

    iget-object v2, p0, Le/e/a/SharedThumbnail319;->bitmap:Ljava/lang/ref/WeakReference;

    invoke-virtual {v2}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/graphics/Bitmap;

    .line 170
    iget-boolean v3, p0, Le/e/a/SharedThumbnail319;->retired:Z

    if-nez v3, :cond_8b

    if-eqz v0, :cond_8b

    if-eqz v1, :cond_8b

    iget v3, v1, Le/e/a/MultiTabs227$Host;->generation:I

    iget v4, p0, Le/e/a/SharedThumbnail319;->generation:I

    if-ne v3, v4, :cond_8b

    iget-object v3, p0, Le/e/a/SharedThumbnail319;->targetTab:Ljava/lang/String;

    if-eqz v3, :cond_8b

    iget-object v3, p0, Le/e/a/SharedThumbnail319;->targetTab:Ljava/lang/String;

    iget-object v4, v1, Le/e/a/MultiTabs227$Host;->currentId:Ljava/lang/String;

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_8b

    .line 171
    iget-object v3, v1, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v3}, Le/e/a/SharedThumbnail319;->allowed(Landroid/app/Activity;)Z

    move-result v3

    if-eqz v3, :cond_8b

    iget-object v1, v1, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-virtual {v1}, Landroid/app/Activity;->hasWindowFocus()Z

    move-result v1

    if-eqz v1, :cond_8b

    invoke-virtual {v0}, Landroid/widget/ImageView;->isAttachedToWindow()Z

    move-result v1

    if-eqz v1, :cond_8b

    invoke-virtual {v0}, Landroid/widget/ImageView;->isShown()Z

    move-result v1

    if-eqz v1, :cond_8b

    .line 172
    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->enabled(Landroid/view/View;)Z

    move-result v1

    if-eqz v1, :cond_8b

    if-eqz v2, :cond_8b

    invoke-virtual {v2}, Landroid/graphics/Bitmap;->isRecycled()Z

    move-result v1

    if-nez v1, :cond_8b

    iget v1, p0, Le/e/a/SharedThumbnail319;->pixels:I

    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getGenerationId()I

    move-result v3

    if-ne v1, v3, :cond_8b

    .line 173
    iget-object v1, p0, Le/e/a/SharedThumbnail319;->key:Ljava/lang/String;

    invoke-virtual {v0}, Landroid/widget/ImageView;->getTag()Ljava/lang/Object;

    move-result-object v3

    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_8b

    invoke-static {v0}, Le/e/a/SharedThumbnail319;->actual(Landroid/widget/ImageView;)Landroid/graphics/Bitmap;

    move-result-object v1

    if-ne v1, v2, :cond_8b

    .line 176
    invoke-super {p0, p1, p2, p3}, Landroid/view/animation/Animation;->getTransformation(JLandroid/view/animation/Transformation;)Z

    move-result p1

    .line 177
    if-nez p1, :cond_8a

    invoke-virtual {p3}, Landroid/view/animation/Transformation;->clear()V

    invoke-direct {p0, v0}, Le/e/a/SharedThumbnail319;->retire(Landroid/widget/ImageView;)V

    .line 178
    :cond_8a
    return p1

    .line 174
    :cond_8b
    invoke-virtual {p3}, Landroid/view/animation/Transformation;->clear()V

    invoke-direct {p0, v0}, Le/e/a/SharedThumbnail319;->retire(Landroid/widget/ImageView;)V

    const/4 p1, 0x0

    return p1
.end method

.method public onViewAttachedToWindow(Landroid/view/View;)V
    .registers 2

    .line 187
    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .registers 3

    .line 189
    move-object v0, p1

    check-cast v0, Landroid/widget/ImageView;

    invoke-direct {p0, v0}, Le/e/a/SharedThumbnail319;->retire(Landroid/widget/ImageView;)V

    .line 190
    invoke-virtual {p1}, Landroid/view/View;->getAnimation()Landroid/view/animation/Animation;

    move-result-object v0

    if-ne v0, p0, :cond_f

    invoke-virtual {p1}, Landroid/view/View;->clearAnimation()V

    .line 191
    :cond_f
    return-void
.end method
