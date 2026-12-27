.class final Le/e/a/TabPreview309;
.super Ljava/lang/Object;


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Le/e/a/TabPreview309$Entry;
    }
.end annotation


# static fields
.field private static final COUNT:I = 0xc

.field private static final TTL:J = 0x1d4c0L

.field private static accountEpoch:J

.field private static final auth:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

.field private static final ownerEpoch:Ljava/util/WeakHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/WeakHashMap<",
            "Landroid/app/Activity;",
            "Ljava/lang/Long;",
            ">;"
        }
    .end annotation
.end field

.field private static prefs:Landroid/content/SharedPreferences;

.field private static final records:Ljava/util/LinkedHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/LinkedHashMap<",
            "Ljava/lang/String;",
            "Le/e/a/TabPreview309$Entry;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method static constructor <clinit>()V
    .registers 4

    new-instance v0, Ljava/util/LinkedHashMap;

    const/high16 v1, 0x3f400000    # 0.75f

    const/4 v2, 0x1

    const/16 v3, 0x10

    invoke-direct {v0, v3, v1, v2}, Ljava/util/LinkedHashMap;-><init>(IFZ)V

    sput-object v0, Le/e/a/TabPreview309;->records:Ljava/util/LinkedHashMap;

    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    sput-object v0, Le/e/a/TabPreview309;->ownerEpoch:Ljava/util/WeakHashMap;

    new-instance v0, Le/e/a/TabPreview309$1;

    invoke-direct {v0}, Le/e/a/TabPreview309$1;-><init>()V

    sput-object v0, Le/e/a/TabPreview309;->auth:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

    return-void
.end method

.method constructor <init>()V
    .registers 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static synthetic access$0()J
    .registers 2

    sget-wide v0, Le/e/a/TabPreview309;->accountEpoch:J

    return-wide v0
.end method

.method static synthetic access$1(J)V
    .registers 2

    sput-wide p0, Le/e/a/TabPreview309;->accountEpoch:J

    return-void
.end method

.method static synthetic access$2(Landroid/view/View;I)Landroid/widget/ListView;
    .registers 2

    invoke-static {p0, p1}, Le/e/a/TabPreview309;->findList(Landroid/view/View;I)Landroid/widget/ListView;

    move-result-object p0

    return-object p0
.end method

.method static synthetic access$3(Landroid/app/Activity;)Z
    .registers 1

    invoke-static {p0}, Le/e/a/TabPreview309;->secure(Landroid/app/Activity;)Z

    move-result p0

    return p0
.end method

.method static capture(Le/e/a/MultiTabs227$Host;Landroid/view/View;)Landroid/graphics/Bitmap;
    .registers 15

    const/4 v0, 0x0

    if-nez p0, :cond_4

    return-object v0

    :cond_4
    :try_start_4
    invoke-static {}, Le/e/a/MultiTabs227;->data()Le/e/a/SavedTabs227;

    move-result-object v1

    iget-object v2, p0, Le/e/a/MultiTabs227$Host;->currentId:Ljava/lang/String;

    invoke-virtual {v1, v2}, Le/e/a/SavedTabs227;->find(Ljava/lang/String;)Le/e/a/SavedTabs227$Tab;

    move-result-object v6

    invoke-static {p0, v6, p1}, Le/e/a/TabPreview309;->validHost(Le/e/a/MultiTabs227$Host;Le/e/a/SavedTabs227$Tab;Landroid/view/View;)Z

    move-result v1

    if-eqz v1, :cond_a1

    invoke-static {p1}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result v1

    if-eqz v1, :cond_a1

    iget-object v1, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v1}, Le/e/a/TabPreview309;->epoch(Landroid/app/Activity;)J

    move-result-wide v9

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v7

    invoke-static {}, Le/e/a/PageCache;->epoch251()J

    move-result-wide v11

    sget-object v1, Le/e/a/TabPreview309;->records:Ljava/util/LinkedHashMap;

    iget-object v2, v6, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    move-object v3, v2

    check-cast v3, Le/e/a/TabPreview309$Entry;

    sget-object v2, Le/e/a/TabPreview235;->CACHE:Landroid/util/LruCache;

    iget-object v4, v6, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-virtual {v2, v4}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/graphics/Bitmap;

    const/16 v4, 0x400

    filled-new-array {v4}, [I

    move-result-object v4

    const/4 v5, 0x0

    invoke-static {p1, v5, v4}, Le/e/a/TabPreview309;->safeTree(Landroid/view/View;I[I)Z

    move-result v4

    if-nez v4, :cond_50

    iget-object p0, v6, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-static {p0}, Le/e/a/TabPreview309;->forget(Ljava/lang/String;)V

    return-object v0

    :cond_50
    if-eqz v2, :cond_64

    invoke-virtual {v2}, Landroid/graphics/Bitmap;->isRecycled()Z

    move-result v4

    if-nez v4, :cond_64

    if-eqz v3, :cond_64

    iget-object v4, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    move-object v5, p1

    invoke-virtual/range {v3 .. v12}, Le/e/a/TabPreview309$Entry;->unchanged(Landroid/app/Activity;Landroid/view/View;Le/e/a/SavedTabs227$Tab;JJJ)Z

    move-result p1

    if-eqz p1, :cond_65

    return-object v2

    :cond_64
    move-object v5, p1

    :cond_65
    iget-object p1, v6, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-static {p1}, Le/e/a/TabPreview309;->forget(Ljava/lang/String;)V

    invoke-static {v5}, Le/e/a/TabFrame220;->snapshot(Landroid/view/View;)Landroid/graphics/Bitmap;

    move-result-object p1

    if-nez p1, :cond_71

    return-object v0

    :cond_71
    iget-object v2, v6, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    new-instance v3, Le/e/a/TabPreview309$Entry;

    iget-object v4, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-direct/range {v3 .. v12}, Le/e/a/TabPreview309$Entry;-><init>(Landroid/app/Activity;Landroid/view/View;Le/e/a/SavedTabs227$Tab;JJJ)V

    invoke-virtual {v1, v2, v3}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    sget-object p0, Le/e/a/TabPreview235;->CACHE:Landroid/util/LruCache;

    iget-object v1, v6, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-virtual {p0, v1, p1}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :goto_84
    sget-object p0, Le/e/a/TabPreview309;->records:Ljava/util/LinkedHashMap;

    invoke-virtual {p0}, Ljava/util/LinkedHashMap;->size()I

    move-result v1

    const/16 v2, 0xc

    if-gt v1, v2, :cond_8f

    return-object p1

    :cond_8f
    invoke-virtual {p0}, Ljava/util/LinkedHashMap;->keySet()Ljava/util/Set;

    move-result-object p0

    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object p0

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Ljava/lang/String;

    invoke-static {p0}, Le/e/a/TabPreview309;->forget(Ljava/lang/String;)V
    :try_end_a0
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_a0} :catch_a1

    goto :goto_84

    :catch_a1
    :cond_a1
    return-object v0
.end method

.method static clear()V
    .registers 1

    sget-object v0, Le/e/a/TabPreview309;->records:Ljava/util/LinkedHashMap;

    invoke-virtual {v0}, Ljava/util/LinkedHashMap;->clear()V

    sget-object v0, Le/e/a/TabPreview235;->CACHE:Landroid/util/LruCache;

    invoke-virtual {v0}, Landroid/util/LruCache;->evictAll()V

    return-void
.end method

.method private static current(Le/e/a/MultiTabs227$Host;)Landroid/view/View;
    .registers 4

    iget-object v0, p0, Le/e/a/MultiTabs227$Host;->current:Ljava/lang/Object;

    if-nez v0, :cond_7

    iget-object p0, p0, Le/e/a/MultiTabs227$Host;->body:Landroid/view/View;

    return-object p0

    :cond_7
    :try_start_7
    iget-object p0, p0, Le/e/a/MultiTabs227$Host;->current:Ljava/lang/Object;

    const-string v0, "V"

    const/4 v1, 0x0

    new-array v2, v1, [Ljava/lang/Class;

    new-array v1, v1, [Ljava/lang/Object;

    invoke-static {p0, v0, v2, v1}, Le/e/a/MultiTabs227;->invoke(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Class;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroid/view/View;
    :try_end_16
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_16} :catch_17

    return-object p0

    :catch_17
    const/4 p0, 0x0

    return-object p0
.end method

.method static departure(Le/e/a/MultiTabs227$Host;)V
    .registers 3

    if-eqz p0, :cond_1b

    iget-object v0, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v0}, Le/e/a/TabPreview309;->enabled(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_1b

    sget-object v0, Le/e/a/TabPager233;->states:Ljava/util/WeakHashMap;

    iget-object v1, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-virtual {v0, v1}, Ljava/util/WeakHashMap;->containsKey(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_1b

    :try_start_14
    invoke-static {p0}, Le/e/a/TabPreview309;->current(Le/e/a/MultiTabs227$Host;)Landroid/view/View;

    move-result-object v0

    invoke-static {p0, v0}, Le/e/a/TabPreview309;->capture(Le/e/a/MultiTabs227$Host;Landroid/view/View;)Landroid/graphics/Bitmap;
    :try_end_1b
    .catch Ljava/lang/RuntimeException; {:try_start_14 .. :try_end_1b} :catch_1b

    :catch_1b
    :cond_1b
    return-void
.end method

.method static destroy(Le/e/a/MultiTabs227$Host;)V
    .registers 5

    sget-object v0, Le/e/a/TabPreview309;->ownerEpoch:Ljava/util/WeakHashMap;

    iget-object v1, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-virtual {v0, v1}, Ljava/util/WeakHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    sget-object v0, Le/e/a/TabPreview309;->records:Ljava/util/LinkedHashMap;

    invoke-virtual {v0}, Ljava/util/LinkedHashMap;->entrySet()Ljava/util/Set;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :cond_11
    :goto_11
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-nez v1, :cond_18

    return-void

    :cond_18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/util/Map$Entry;

    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Le/e/a/TabPreview309$Entry;

    iget-object v2, v2, Le/e/a/TabPreview309$Entry;->owner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v2}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/app/Activity;

    if-eqz v2, :cond_32

    iget-object v3, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    if-ne v2, v3, :cond_11

    :cond_32
    sget-object v2, Le/e/a/TabPreview235;->CACHE:Landroid/util/LruCache;

    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    invoke-virtual {v2, v1}, Landroid/util/LruCache;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-interface {v0}, Ljava/util/Iterator;->remove()V

    goto :goto_11
.end method

.method private static enabled(Landroid/app/Activity;)Z
    .registers 3

    if-eqz p0, :cond_22

    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z

    move-result v0

    if-nez v0, :cond_22

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v0

    if-nez v0, :cond_22

    invoke-static {}, Le/e/a/MultiTabs227;->enabled()Z

    move-result v0

    if-eqz v0, :cond_22

    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "tab_swipe_animation"

    const/4 v1, 0x1

    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p0

    if-eqz p0, :cond_22

    return v1

    :cond_22
    const/4 p0, 0x0

    return p0
.end method

.method static epoch(Landroid/app/Activity;)J
    .registers 3

    sget-object v0, Le/e/a/TabPreview309;->prefs:Landroid/content/SharedPreferences;

    if-nez v0, :cond_13

    invoke-virtual {p0}, Landroid/app/Activity;->getApplicationContext()Landroid/content/Context;

    move-result-object p0

    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    sput-object p0, Le/e/a/TabPreview309;->prefs:Landroid/content/SharedPreferences;

    sget-object v0, Le/e/a/TabPreview309;->auth:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

    invoke-interface {p0, v0}, Landroid/content/SharedPreferences;->registerOnSharedPreferenceChangeListener(Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;)V

    :cond_13
    sget-wide v0, Le/e/a/TabPreview309;->accountEpoch:J

    return-wide v0
.end method

.method private static findList(Landroid/view/View;I)Landroid/widget/ListView;
    .registers 7

    instance-of v0, p0, Landroid/widget/ListView;

    if-eqz v0, :cond_7

    check-cast p0, Landroid/widget/ListView;

    return-object p0

    :cond_7
    const/16 v0, 0xc

    const/4 v1, 0x0

    if-ge p1, v0, :cond_36

    instance-of v0, p0, Landroid/view/ViewGroup;

    if-eqz v0, :cond_36

    check-cast p0, Landroid/view/ViewGroup;

    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v0

    const/16 v2, 0x30

    invoke-static {v0, v2}, Ljava/lang/Math;->min(II)I

    move-result v0

    const/4 v2, 0x0

    :goto_1d
    if-lt v2, v0, :cond_20

    return-object v1

    :cond_20
    invoke-virtual {p0, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v3

    add-int/lit8 v4, p1, 0x1

    invoke-static {v3, v4}, Le/e/a/TabPreview309;->findList(Landroid/view/View;I)Landroid/widget/ListView;

    move-result-object v3

    if-eqz v3, :cond_33

    invoke-virtual {v3}, Landroid/widget/ListView;->isShown()Z

    move-result v4

    if-eqz v4, :cond_33

    return-object v3

    :cond_33
    add-int/lit8 v2, v2, 0x1

    goto :goto_1d

    :cond_36
    return-object v1
.end method

.method static forget(Ljava/lang/String;)V
    .registers 2

    sget-object v0, Le/e/a/TabPreview309;->records:Ljava/util/LinkedHashMap;

    invoke-virtual {v0, p0}, Ljava/util/LinkedHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    sget-object v0, Le/e/a/TabPreview235;->CACHE:Landroid/util/LruCache;

    invoke-virtual {v0, p0}, Landroid/util/LruCache;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    return-void
.end method

.method static get(Le/e/a/MultiTabs227$Host;Le/e/a/SavedTabs227$Tab;Landroid/view/View;)Landroid/graphics/Bitmap;
    .registers 15

    const/4 v0, 0x0

    if-eqz p0, :cond_5b

    if-eqz p1, :cond_5b

    iget-object v1, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v1}, Le/e/a/TabPreview309;->enabled(Landroid/app/Activity;)Z

    move-result v1

    if-eqz v1, :cond_5b

    iget-object v1, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v1}, Le/e/a/TabPreview309;->secure(Landroid/app/Activity;)Z

    move-result v1

    if-nez v1, :cond_5b

    iget-object v1, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v1}, Le/e/a/TabPreview309;->sameAuth(Landroid/app/Activity;)Z

    move-result v1

    if-eqz v1, :cond_5b

    :try_start_1d
    sget-object v1, Le/e/a/TabPreview309;->records:Ljava/util/LinkedHashMap;

    iget-object v2, p1, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    move-object v2, v1

    check-cast v2, Le/e/a/TabPreview309$Entry;

    sget-object v1, Le/e/a/TabPreview235;->CACHE:Landroid/util/LruCache;

    iget-object v3, p1, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-virtual {v1, v3}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/graphics/Bitmap;

    if-eqz v2, :cond_55

    if-eqz v1, :cond_55

    invoke-virtual {v1}, Landroid/graphics/Bitmap;->isRecycled()Z

    move-result v3

    if-nez v3, :cond_55

    iget-object v3, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v6

    iget-object p0, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {p0}, Le/e/a/TabPreview309;->epoch(Landroid/app/Activity;)J

    move-result-wide v8

    invoke-static {}, Le/e/a/PageCache;->epoch251()J

    move-result-wide v10

    move-object v5, p1

    move-object v4, p2

    invoke-virtual/range {v2 .. v11}, Le/e/a/TabPreview309$Entry;->live(Landroid/app/Activity;Landroid/view/View;Le/e/a/SavedTabs227$Tab;JJJ)Z

    move-result p0

    if-eqz p0, :cond_56

    return-object v1

    :cond_55
    move-object v5, p1

    :cond_56
    iget-object p0, v5, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-static {p0}, Le/e/a/TabPreview309;->forget(Ljava/lang/String;)V
    :try_end_5b
    .catch Ljava/lang/RuntimeException; {:try_start_1d .. :try_end_5b} :catch_5b

    :catch_5b
    :cond_5b
    return-object v0
.end method

.method static observe(Landroid/app/Activity;)V
    .registers 4

    :try_start_0
    sget-object v0, Le/e/a/TabPreview309;->ownerEpoch:Ljava/util/WeakHashMap;

    invoke-static {p0}, Le/e/a/TabPreview309;->epoch(Landroid/app/Activity;)J

    move-result-wide v1

    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v1

    invoke-virtual {v0, p0, v1}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_d
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_d} :catch_e

    return-void

    :catch_e
    sget-object v0, Le/e/a/TabPreview309;->ownerEpoch:Ljava/util/WeakHashMap;

    invoke-virtual {v0, p0}, Ljava/util/WeakHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    return-void
.end method

.method private static safeTree(Landroid/view/View;I[I)Z
    .registers 8

    const/4 v0, 0x0

    if-nez p0, :cond_4

    return v0

    :cond_4
    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    move-result v1

    const/4 v2, 0x1

    if-nez v1, :cond_c

    return v2

    :cond_c
    aget v1, p2, v0

    sub-int/2addr v1, v2

    aput v1, p2, v0

    if-ltz v1, :cond_41

    const/16 v1, 0x10

    if-gt p1, v1, :cond_41

    instance-of v1, p0, Landroid/view/SurfaceView;

    if-nez v1, :cond_41

    instance-of v1, p0, Landroid/view/TextureView;

    if-nez v1, :cond_41

    instance-of v1, p0, Landroid/webkit/WebView;

    if-nez v1, :cond_41

    instance-of v1, p0, Landroid/view/ViewGroup;

    if-eqz v1, :cond_40

    check-cast p0, Landroid/view/ViewGroup;

    const/4 v1, 0x0

    :goto_2a
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v3

    if-ge v1, v3, :cond_40

    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v3

    add-int/lit8 v4, p1, 0x1

    invoke-static {v3, v4, p2}, Le/e/a/TabPreview309;->safeTree(Landroid/view/View;I[I)Z

    move-result v3

    if-nez v3, :cond_3d

    return v0

    :cond_3d
    add-int/lit8 v1, v1, 0x1

    goto :goto_2a

    :cond_40
    return v2

    :cond_41
    return v0
.end method

.method static sameAuth(Landroid/app/Activity;)Z
    .registers 6

    const/4 v0, 0x0

    :try_start_1
    sget-object v1, Le/e/a/TabPreview309;->ownerEpoch:Ljava/util/WeakHashMap;

    invoke-virtual {v1, p0}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Long;

    if-eqz v1, :cond_19

    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    move-result-wide v1

    invoke-static {p0}, Le/e/a/TabPreview309;->epoch(Landroid/app/Activity;)J

    move-result-wide v3
    :try_end_13
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_13} :catch_19

    cmp-long p0, v1, v3

    if-nez p0, :cond_19

    const/4 p0, 0x1

    return p0

    :catch_19
    :cond_19
    return v0
.end method

.method private static secure(Landroid/app/Activity;)Z
    .registers 1

    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object p0

    if-eqz p0, :cond_12

    invoke-virtual {p0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object p0

    iget p0, p0, Landroid/view/WindowManager$LayoutParams;->flags:I

    and-int/lit16 p0, p0, 0x2000

    if-nez p0, :cond_12

    const/4 p0, 0x0

    return p0

    :cond_12
    const/4 p0, 0x1

    return p0
.end method

.method private static validHost(Le/e/a/MultiTabs227$Host;Le/e/a/SavedTabs227$Tab;Landroid/view/View;)Z
    .registers 4

    if-eqz p0, :cond_4f

    iget-object v0, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v0}, Le/e/a/TabPreview309;->enabled(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_4f

    iget-object v0, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {v0}, Le/e/a/TabPreview309;->secure(Landroid/app/Activity;)Z

    move-result v0

    if-nez v0, :cond_4f

    iget-object p0, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {p0}, Le/e/a/TabPreview309;->sameAuth(Landroid/app/Activity;)Z

    move-result p0

    if-eqz p0, :cond_4f

    if-eqz p1, :cond_4f

    iget-object p0, p1, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    if-eqz p0, :cond_4f

    const/4 p0, 0x0

    invoke-static {p1, p0}, Le/e/a/VideoTabInlineController248;->videoSwipe(Le/e/a/SavedTabs227$Tab;Le/e/a/SavedTabs227$Tab;)Z

    move-result p0

    if-nez p0, :cond_4f

    if-eqz p2, :cond_4f

    invoke-virtual {p2}, Landroid/view/View;->isAttachedToWindow()Z

    move-result p0

    if-eqz p0, :cond_4f

    invoke-virtual {p2}, Landroid/view/View;->isShown()Z

    move-result p0

    if-eqz p0, :cond_4f

    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    move-result p0

    if-lez p0, :cond_4f

    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    move-result p0

    if-lez p0, :cond_4f

    invoke-virtual {p2}, Landroid/view/View;->isLayoutRequested()Z

    move-result p0

    if-nez p0, :cond_4f

    invoke-virtual {p2}, Landroid/view/View;->getWindowVisibility()I

    move-result p0

    if-nez p0, :cond_4f

    const/4 p0, 0x1

    return p0

    :cond_4f
    const/4 p0, 0x0

    return p0
.end method
