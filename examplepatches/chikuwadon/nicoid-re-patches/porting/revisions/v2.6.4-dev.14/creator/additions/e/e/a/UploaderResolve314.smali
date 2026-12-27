.class final Le/e/a/UploaderResolve314;
.super Ljava/lang/Object;

# interfaces
.implements Ljava/lang/Runnable;
.implements Landroid/content/DialogInterface$OnDismissListener;
.implements Landroid/app/Application$ActivityLifecycleCallbacks;


# static fields
.field private static final CREATOR:Landroid/util/LruCache;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Landroid/util/LruCache<",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private static active:Le/e/a/UploaderResolve314;

.field private static cacheEpoch:J

.field private static cacheExpires:J


# instance fields
.field private app:Landroid/app/Application;

.field private final epoch:J

.field private volatile fallback:Z

.field private loading:Landroid/app/AlertDialog;

.field private final owner:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Landroid/app/Activity;",
            ">;"
        }
    .end annotation
.end field

.field private final pageGeneration:I

.field private final pageOwner:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Le/e/a/MultiTabs227$Host;",
            ">;"
        }
    .end annotation
.end field

.field private volatile result:Ljava/lang/String;

.field private final tabId:Ljava/lang/String;

.field private final tabbed:Z

.field private final task:Le/e/a/NetworkTask;

.field private final videoId:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .registers 2

    new-instance v0, Landroid/util/LruCache;

    const/16 v1, 0xc

    invoke-direct {v0, v1}, Landroid/util/LruCache;-><init>(I)V

    sput-object v0, Le/e/a/UploaderResolve314;->CREATOR:Landroid/util/LruCache;

    const-wide/high16 v0, -0x8000000000000000L

    sput-wide v0, Le/e/a/UploaderResolve314;->cacheEpoch:J

    return-void
.end method

.method private constructor <init>(Landroid/app/Activity;Ljava/lang/String;J)V
    .registers 7

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Le/e/a/NetworkTask;

    invoke-direct {v0}, Le/e/a/NetworkTask;-><init>()V

    iput-object v0, p0, Le/e/a/UploaderResolve314;->task:Le/e/a/NetworkTask;

    new-instance v0, Ljava/lang/ref/WeakReference;

    invoke-direct {v0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object v0, p0, Le/e/a/UploaderResolve314;->owner:Ljava/lang/ref/WeakReference;

    sget-object v0, Le/e/a/MultiTabs227;->HOSTS:Ljava/util/Map;

    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Le/e/a/MultiTabs227$Host;

    new-instance v0, Ljava/lang/ref/WeakReference;

    invoke-direct {v0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    iput-object v0, p0, Le/e/a/UploaderResolve314;->pageOwner:Ljava/lang/ref/WeakReference;

    const/4 v0, 0x0

    if-eqz p1, :cond_25

    const/4 v1, 0x1

    goto :goto_26

    :cond_25
    const/4 v1, 0x0

    :goto_26
    iput-boolean v1, p0, Le/e/a/UploaderResolve314;->tabbed:Z

    if-eqz p1, :cond_2c

    iget v0, p1, Le/e/a/MultiTabs227$Host;->generation:I

    :cond_2c
    iput v0, p0, Le/e/a/UploaderResolve314;->pageGeneration:I

    if-nez p1, :cond_32

    const/4 p1, 0x0

    goto :goto_34

    :cond_32
    iget-object p1, p1, Le/e/a/MultiTabs227$Host;->currentId:Ljava/lang/String;

    :goto_34
    iput-object p1, p0, Le/e/a/UploaderResolve314;->tabId:Ljava/lang/String;

    iput-wide p3, p0, Le/e/a/UploaderResolve314;->epoch:J

    iput-object p2, p0, Le/e/a/UploaderResolve314;->videoId:Ljava/lang/String;

    return-void
.end method

.method static creator(Ljava/lang/String;Lorg/json/JSONObject;)Ljava/lang/String;
    .registers 5

    invoke-static {p0}, Le/e/a/UploaderResolve314;->validId(Ljava/lang/String;)Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_85

    if-eqz p1, :cond_85

    invoke-static {p1, p0}, Le/e/a/DetailData;->matchesWatch(Lorg/json/JSONObject;Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_10

    return-object v1

    :cond_10
    const-string p0, "video"

    invoke-virtual {p1, p0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object p0

    if-eqz p0, :cond_85

    const-string v0, "id"

    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Le/e/a/UploaderResolve314;->validId(Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_85

    invoke-static {p1}, Le/e/a/UploaderResolve314;->restricted(Lorg/json/JSONObject;)Z

    move-result p0

    if-eqz p0, :cond_2b

    return-object v1

    :cond_2b
    const-string p0, "channel"

    invoke-virtual {p1, p0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v2

    if-eqz v2, :cond_57

    invoke-virtual {v2, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string p1, "(?:ch)?[1-9][0-9]{0,19}"

    invoke-virtual {p0, p1}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result p1

    if-eqz p1, :cond_56

    const-string p1, "ch"

    invoke-virtual {p0, p1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_48

    return-object p0

    :cond_48
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, p1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    :goto_51
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0

    :cond_56
    return-object v1

    :cond_57
    invoke-virtual {p1, p0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_64

    invoke-virtual {p1, p0}, Lorg/json/JSONObject;->isNull(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_64

    return-object v1

    :cond_64
    const-string p0, "owner"

    invoke-virtual {p1, p0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object p0

    if-nez p0, :cond_6d

    return-object v1

    :cond_6d
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string p1, "[1-9][0-9]{0,19}"

    invoke-virtual {p0, p1}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result p1

    if-eqz p1, :cond_85

    new-instance p1, Ljava/lang/StringBuilder;

    const-string v0, "u:"

    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    goto :goto_51

    :cond_85
    return-object v1
.end method

.method private current(Landroid/app/Activity;)Z
    .registers 8

    sget-object v0, Le/e/a/UploaderResolve314;->active:Le/e/a/UploaderResolve314;

    const/4 v1, 0x0

    if-ne v0, p0, :cond_55

    invoke-static {p1}, Le/e/a/UploaderResolve314;->foreground(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_55

    iget-object v0, p0, Le/e/a/UploaderResolve314;->owner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne v0, p1, :cond_55

    iget-object v0, p0, Le/e/a/UploaderResolve314;->task:Le/e/a/NetworkTask;

    invoke-virtual {v0}, Le/e/a/NetworkTask;->cancelled()Z

    move-result v0

    if-nez v0, :cond_55

    invoke-static {p1}, Le/e/a/SessionCookies194;->generation314(Landroid/content/Context;)J

    move-result-wide v2

    iget-wide v4, p0, Le/e/a/UploaderResolve314;->epoch:J

    cmp-long v0, v2, v4

    if-nez v0, :cond_55

    sget-object v0, Le/e/a/MultiTabs227;->HOSTS:Ljava/util/Map;

    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Le/e/a/MultiTabs227$Host;

    iget-boolean v0, p0, Le/e/a/UploaderResolve314;->tabbed:Z

    const/4 v2, 0x1

    if-nez v0, :cond_36

    if-nez p1, :cond_35

    return v2

    :cond_35
    return v1

    :cond_36
    if-eqz p1, :cond_55

    iget-object v0, p0, Le/e/a/UploaderResolve314;->pageOwner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne v0, p1, :cond_55

    iget v0, p1, Le/e/a/MultiTabs227$Host;->generation:I

    iget v3, p0, Le/e/a/UploaderResolve314;->pageGeneration:I

    if-ne v0, v3, :cond_55

    iget-object v0, p0, Le/e/a/UploaderResolve314;->tabId:Ljava/lang/String;

    iget-object p1, p1, Le/e/a/MultiTabs227$Host;->currentId:Ljava/lang/String;

    if-nez v0, :cond_50

    if-nez p1, :cond_4f

    return v2

    :cond_4f
    return v1

    :cond_50
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    return p1

    :cond_55
    return v1
.end method

.method private deliver()V
    .registers 10

    iget-object v0, p0, Le/e/a/UploaderResolve314;->owner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/Activity;

    const/4 v1, 0x0

    :try_start_9
    invoke-direct {p0, v0}, Le/e/a/UploaderResolve314;->current(Landroid/app/Activity;)Z

    move-result v2
    :try_end_d
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_d} :catch_5b
    .catch Ljava/lang/LinkageError; {:try_start_9 .. :try_end_d} :catch_5b

    if-nez v2, :cond_13

    :try_start_f
    invoke-direct {p0}, Le/e/a/UploaderResolve314;->finish()V

    return-void

    :cond_13
    iget-object v3, p0, Le/e/a/UploaderResolve314;->result:Ljava/lang/String;

    iget-boolean v4, p0, Le/e/a/UploaderResolve314;->fallback:Z

    if-eqz v4, :cond_22

    if-nez v3, :cond_22

    invoke-static {v0}, Le/e/a/SessionCookies194;->hasSession257(Landroid/content/Context;)Z

    move-result v4

    if-eqz v4, :cond_22

    const/4 v1, 0x1

    :cond_22
    invoke-direct {p0}, Le/e/a/UploaderResolve314;->finish()V

    invoke-static {v0}, Le/e/a/UploaderResolve314;->foreground(Landroid/app/Activity;)Z

    move-result v4

    if-eqz v4, :cond_6a

    invoke-static {v0}, Le/e/a/SessionCookies194;->generation314(Landroid/content/Context;)J

    move-result-wide v4

    iget-wide v6, p0, Le/e/a/UploaderResolve314;->epoch:J

    cmp-long v8, v4, v6

    if-nez v8, :cond_6a

    if-eqz v3, :cond_4c

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v4

    invoke-static {v6, v7, v4, v5}, Le/e/a/UploaderResolve314;->prune(JJ)V

    sget-object v1, Le/e/a/UploaderResolve314;->CREATOR:Landroid/util/LruCache;

    iget-object v4, p0, Le/e/a/UploaderResolve314;->videoId:Ljava/lang/String;

    invoke-virtual {v1, v4, v3}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    invoke-static {v0, v3}, Le/e/a/UploaderMenu277;->openResolved314(Landroid/app/Activity;Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_6a

    goto :goto_54

    :cond_4c
    if-eqz v1, :cond_54

    iget-object v1, p0, Le/e/a/UploaderResolve314;->videoId:Ljava/lang/String;

    invoke-static {v0, v1, v6, v7}, Le/e/a/UploaderMenu277;->legacyOpen314(Landroid/app/Activity;Ljava/lang/String;J)V

    return-void

    :cond_54
    :goto_54
    invoke-static {v0}, Le/e/a/UploaderMenu277;->unavailable(Landroid/app/Activity;)V
    :try_end_57
    .catch Ljava/lang/RuntimeException; {:try_start_f .. :try_end_57} :catch_58
    .catch Ljava/lang/LinkageError; {:try_start_f .. :try_end_57} :catch_58

    return-void

    :catch_58
    nop

    move v1, v2

    goto :goto_5c

    :catch_5b
    nop

    :goto_5c
    invoke-direct {p0}, Le/e/a/UploaderResolve314;->finish()V

    if-eqz v1, :cond_6a

    invoke-static {v0}, Le/e/a/UploaderResolve314;->foreground(Landroid/app/Activity;)Z

    move-result v1

    if-eqz v1, :cond_6a

    invoke-static {v0}, Le/e/a/UploaderMenu277;->unavailable(Landroid/app/Activity;)V

    :cond_6a
    return-void
.end method

.method private finish()V
    .registers 3

    sget-object v0, Le/e/a/UploaderResolve314;->active:Le/e/a/UploaderResolve314;

    const/4 v1, 0x0

    if-ne v0, p0, :cond_7

    sput-object v1, Le/e/a/UploaderResolve314;->active:Le/e/a/UploaderResolve314;

    :cond_7
    iget-object v0, p0, Le/e/a/UploaderResolve314;->task:Le/e/a/NetworkTask;

    invoke-virtual {v0}, Le/e/a/NetworkTask;->cancel()V

    iget-object v0, p0, Le/e/a/UploaderResolve314;->app:Landroid/app/Application;

    iput-object v1, p0, Le/e/a/UploaderResolve314;->app:Landroid/app/Application;

    if-eqz v0, :cond_17

    :try_start_12
    invoke-virtual {v0, p0}, Landroid/app/Application;->unregisterActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V
    :try_end_15
    .catch Ljava/lang/RuntimeException; {:try_start_12 .. :try_end_15} :catch_16

    goto :goto_17

    :catch_16
    nop

    :cond_17
    :goto_17
    iget-object v0, p0, Le/e/a/UploaderResolve314;->loading:Landroid/app/AlertDialog;

    iput-object v1, p0, Le/e/a/UploaderResolve314;->loading:Landroid/app/AlertDialog;

    if-eqz v0, :cond_23

    :try_start_1d
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog;->setOnDismissListener(Landroid/content/DialogInterface$OnDismissListener;)V

    invoke-virtual {v0}, Landroid/app/AlertDialog;->dismiss()V
    :try_end_23
    .catch Ljava/lang/RuntimeException; {:try_start_1d .. :try_end_23} :catch_23

    :catch_23
    :cond_23
    return-void
.end method

.method private static foreground(Landroid/app/Activity;)Z
    .registers 2

    if-eqz p0, :cond_18

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v0

    if-nez v0, :cond_18

    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z

    move-result v0

    if-nez v0, :cond_18

    sget-object v0, Le/e/a/TabRoutes228;->foreground:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne v0, p0, :cond_18

    const/4 p0, 0x1

    return p0

    :cond_18
    const/4 p0, 0x0

    return p0
.end method

.method private static prune(JJ)V
    .registers 7

    sget-wide v0, Le/e/a/UploaderResolve314;->cacheEpoch:J

    cmp-long v2, v0, p0

    if-nez v2, :cond_d

    sget-wide v0, Le/e/a/UploaderResolve314;->cacheExpires:J

    cmp-long v2, p2, v0

    if-gez v2, :cond_d

    return-void

    :cond_d
    sget-object v0, Le/e/a/UploaderResolve314;->CREATOR:Landroid/util/LruCache;

    invoke-virtual {v0}, Landroid/util/LruCache;->evictAll()V

    sput-wide p0, Le/e/a/UploaderResolve314;->cacheEpoch:J

    const-wide/16 p0, 0x7530

    add-long/2addr p2, p0

    sput-wide p2, Le/e/a/UploaderResolve314;->cacheExpires:J

    return-void
.end method

.method private static restricted(Lorg/json/JSONObject;)Z
    .registers 5

    const/4 v0, 0x1

    if-nez p0, :cond_4

    return v0

    :cond_4
    const-string v1, "video"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v1

    if-eqz v1, :cond_48

    invoke-static {p0}, Le/e/a/PaidVideos;->watchRequired(Lorg/json/JSONObject;)Z

    move-result v2

    if-nez v2, :cond_48

    const-string v2, "reasonCode"

    invoke-virtual {p0, v2}, Lorg/json/JSONObject;->isNull(Ljava/lang/String;)Z

    move-result v3

    if-nez v3, :cond_26

    const-string v3, ""

    invoke-virtual {p0, v2, v3}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result p0

    if-eqz p0, :cond_48

    :cond_26
    const-string p0, "isPrivate"

    invoke-virtual {v1, p0}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_48

    const-string p0, "isDeleted"

    invoke-virtual {v1, p0}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_48

    const-string p0, "isAuthenticationRequired"

    invoke-virtual {v1, p0}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_48

    const-string p0, "isHarmful"

    invoke-virtual {v1, p0}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_48

    const/4 p0, 0x0

    return p0

    :cond_48
    return v0
.end method

.method static start(Landroid/app/Activity;Ljava/lang/String;)V
    .registers 7

    invoke-static {p0}, Le/e/a/UploaderResolve314;->foreground(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_da

    invoke-static {p1}, Le/e/a/UploaderResolve314;->validId(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_da

    :try_start_c
    invoke-static {p0}, Le/e/a/SessionCookies194;->generation314(Landroid/content/Context;)J

    move-result-wide v0

    sget-object v2, Le/e/a/UploaderResolve314;->active:Le/e/a/UploaderResolve314;

    if-eqz v2, :cond_29

    iget-object v2, v2, Le/e/a/UploaderResolve314;->videoId:Ljava/lang/String;

    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_24

    sget-object v2, Le/e/a/UploaderResolve314;->active:Le/e/a/UploaderResolve314;

    invoke-direct {v2, p0}, Le/e/a/UploaderResolve314;->current(Landroid/app/Activity;)Z

    move-result v2

    if-nez v2, :cond_da

    :cond_24
    sget-object v2, Le/e/a/UploaderResolve314;->active:Le/e/a/UploaderResolve314;

    invoke-direct {v2}, Le/e/a/UploaderResolve314;->finish()V

    :cond_29
    invoke-static {}, Le/e/a/UploaderMenu277;->invalidateLegacy314()V

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v2

    invoke-static {v0, v1, v2, v3}, Le/e/a/UploaderResolve314;->prune(JJ)V

    sget-object v2, Le/e/a/UploaderResolve314;->CREATOR:Landroid/util/LruCache;

    invoke-virtual {v2, p1}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/String;

    if-eqz v2, :cond_55

    invoke-static {p0}, Le/e/a/UploaderResolve314;->foreground(Landroid/app/Activity;)Z

    move-result p1

    if-eqz p1, :cond_da

    invoke-static {p0}, Le/e/a/SessionCookies194;->generation314(Landroid/content/Context;)J

    move-result-wide v3

    cmp-long p1, v3, v0

    if-nez p1, :cond_da

    invoke-static {p0, v2}, Le/e/a/UploaderMenu277;->openResolved314(Landroid/app/Activity;Ljava/lang/String;)Z

    move-result p1

    if-nez p1, :cond_da

    invoke-static {p0}, Le/e/a/UploaderMenu277;->unavailable(Landroid/app/Activity;)V

    return-void

    :cond_55
    new-instance v2, Le/e/a/UploaderResolve314;

    invoke-direct {v2, p0, p1, v0, v1}, Le/e/a/UploaderResolve314;-><init>(Landroid/app/Activity;Ljava/lang/String;J)V

    sput-object v2, Le/e/a/UploaderResolve314;->active:Le/e/a/UploaderResolve314;
    :try_end_5c
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_5c} :catch_d0
    .catch Ljava/lang/LinkageError; {:try_start_c .. :try_end_5c} :catch_d0

    :try_start_5c
    invoke-virtual {p0}, Landroid/app/Activity;->getApplication()Landroid/app/Application;

    move-result-object p1

    iput-object p1, v2, Le/e/a/UploaderResolve314;->app:Landroid/app/Application;

    invoke-virtual {p1, v2}, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V

    new-instance p1, Landroid/widget/FrameLayout;

    invoke-direct {p1, p0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    const/16 v0, 0x18

    invoke-static {p0, v0}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v0

    invoke-virtual {p1, v0, v0, v0, v0}, Landroid/widget/FrameLayout;->setPadding(IIII)V

    invoke-static {p0}, Le/e/a/LoadingMotion314;->create(Landroid/content/Context;)Landroid/widget/ProgressBar;

    move-result-object v0

    invoke-static {p0}, Le/e/a/UploaderMenu277;->label(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/ProgressBar;->setContentDescription(Ljava/lang/CharSequence;)V

    const/16 v1, 0x28

    invoke-static {p0, v1}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v1

    new-instance v3, Landroid/widget/FrameLayout$LayoutParams;

    const/16 v4, 0x11

    invoke-direct {v3, v1, v1, v4}, Landroid/widget/FrameLayout$LayoutParams;-><init>(III)V

    invoke-virtual {p1, v0, v3}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    invoke-static {p0}, Le/e/a/UiDialogs;->builder(Landroid/content/Context;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    invoke-static {p0}, Le/e/a/UploaderMenu277;->label(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    invoke-virtual {v0, p1}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const/high16 v0, 0x1040000

    const/4 v1, 0x0

    invoke-virtual {p1, v0, v1}, Landroid/app/AlertDialog$Builder;->setNegativeButton(ILandroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object p1

    iput-object p1, v2, Le/e/a/UploaderResolve314;->loading:Landroid/app/AlertDialog;

    const/4 v0, 0x1

    invoke-virtual {p1, v0}, Landroid/app/AlertDialog;->setCancelable(Z)V

    iget-object p1, v2, Le/e/a/UploaderResolve314;->loading:Landroid/app/AlertDialog;

    invoke-virtual {p1, v2}, Landroid/app/AlertDialog;->setOnDismissListener(Landroid/content/DialogInterface$OnDismissListener;)V

    iget-object p1, v2, Le/e/a/UploaderResolve314;->loading:Landroid/app/AlertDialog;

    invoke-static {p1}, Le/e/a/UiDialogs;->show(Landroid/app/AlertDialog;)V

    iget-object p1, v2, Le/e/a/UploaderResolve314;->task:Le/e/a/NetworkTask;

    invoke-static {}, Le/e/a/VideoDetails;->access$4()Ljava/util/concurrent/ExecutorService;

    move-result-object v0

    invoke-virtual {p1, v0, v2}, Le/e/a/NetworkTask;->start(Ljava/util/concurrent/ExecutorService;Ljava/lang/Runnable;)V
    :try_end_c2
    .catch Ljava/lang/RuntimeException; {:try_start_5c .. :try_end_c2} :catch_c3
    .catch Ljava/lang/LinkageError; {:try_start_5c .. :try_end_c2} :catch_c3

    return-void

    :catch_c3
    :try_start_c3
    invoke-direct {v2}, Le/e/a/UploaderResolve314;->finish()V

    invoke-static {p0}, Le/e/a/UploaderResolve314;->foreground(Landroid/app/Activity;)Z

    move-result p1

    if-eqz p1, :cond_da

    invoke-static {p0}, Le/e/a/UploaderMenu277;->unavailable(Landroid/app/Activity;)V
    :try_end_cf
    .catch Ljava/lang/RuntimeException; {:try_start_c3 .. :try_end_cf} :catch_d0
    .catch Ljava/lang/LinkageError; {:try_start_c3 .. :try_end_cf} :catch_d0

    goto :goto_da

    :catch_d0
    nop

    invoke-static {p0}, Le/e/a/UploaderResolve314;->foreground(Landroid/app/Activity;)Z

    move-result p1

    if-eqz p1, :cond_da

    invoke-static {p0}, Le/e/a/UploaderMenu277;->unavailable(Landroid/app/Activity;)V

    :cond_da
    :goto_da
    return-void
.end method

.method private static validId(Ljava/lang/String;)Z
    .registers 3

    if-eqz p0, :cond_14

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v0

    const/16 v1, 0x20

    if-gt v0, v1, :cond_14

    const-string v0, "(?:sm|nm|so|ss)?[0-9]+"

    invoke-virtual {p0, v0}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_14

    const/4 p0, 0x1

    return p0

    :cond_14
    const/4 p0, 0x0

    return p0
.end method


# virtual methods
.method public onActivityCreated(Landroid/app/Activity;Landroid/os/Bundle;)V
    .registers 3

    return-void
.end method

.method public onActivityDestroyed(Landroid/app/Activity;)V
    .registers 3

    iget-object v0, p0, Le/e/a/UploaderResolve314;->owner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne p1, v0, :cond_b

    invoke-direct {p0}, Le/e/a/UploaderResolve314;->finish()V

    :cond_b
    return-void
.end method

.method public onActivityPaused(Landroid/app/Activity;)V
    .registers 3

    iget-object v0, p0, Le/e/a/UploaderResolve314;->owner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne p1, v0, :cond_b

    invoke-direct {p0}, Le/e/a/UploaderResolve314;->finish()V

    :cond_b
    return-void
.end method

.method public onActivityResumed(Landroid/app/Activity;)V
    .registers 2

    return-void
.end method

.method public onActivitySaveInstanceState(Landroid/app/Activity;Landroid/os/Bundle;)V
    .registers 3

    return-void
.end method

.method public onActivityStarted(Landroid/app/Activity;)V
    .registers 2

    return-void
.end method

.method public onActivityStopped(Landroid/app/Activity;)V
    .registers 3

    iget-object v0, p0, Le/e/a/UploaderResolve314;->owner:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-ne p1, v0, :cond_b

    invoke-direct {p0}, Le/e/a/UploaderResolve314;->finish()V

    :cond_b
    return-void
.end method

.method public onDismiss(Landroid/content/DialogInterface;)V
    .registers 2

    invoke-direct {p0}, Le/e/a/UploaderResolve314;->finish()V

    return-void
.end method

.method public run()V
    .registers 6

    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    move-result-object v0

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    if-ne v0, v1, :cond_e

    invoke-direct {p0}, Le/e/a/UploaderResolve314;->deliver()V

    return-void

    :cond_e
    iget-object v0, p0, Le/e/a/UploaderResolve314;->task:Le/e/a/NetworkTask;

    invoke-virtual {v0}, Le/e/a/NetworkTask;->cancelled()Z

    move-result v0

    if-nez v0, :cond_92

    const/4 v0, 0x0

    :try_start_17
    iget-object v2, p0, Le/e/a/UploaderResolve314;->videoId:Ljava/lang/String;

    iget-object v3, p0, Le/e/a/UploaderResolve314;->task:Le/e/a/NetworkTask;

    invoke-static {v2, v3}, Le/e/a/VideoMetadata192;->watch(Ljava/lang/String;Le/e/a/NetworkTask;)Lorg/json/JSONObject;

    move-result-object v2

    if-nez v2, :cond_23

    const/4 v3, 0x0

    goto :goto_29

    :cond_23
    const-string v3, "video"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v3

    :goto_29
    if-eqz v3, :cond_85

    const-string v4, "id"

    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Le/e/a/UploaderResolve314;->validId(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_85

    iget-object v3, p0, Le/e/a/UploaderResolve314;->videoId:Ljava/lang/String;

    invoke-static {v2, v3}, Le/e/a/DetailData;->matchesWatch(Lorg/json/JSONObject;Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_85

    iget-object v3, p0, Le/e/a/UploaderResolve314;->videoId:Ljava/lang/String;

    invoke-static {v3, v2}, Le/e/a/UploaderResolve314;->creator(Ljava/lang/String;Lorg/json/JSONObject;)Ljava/lang/String;

    move-result-object v3

    iput-object v3, p0, Le/e/a/UploaderResolve314;->result:Ljava/lang/String;

    iget-object v3, p0, Le/e/a/UploaderResolve314;->result:Ljava/lang/String;

    if-nez v3, :cond_63

    invoke-static {v2}, Le/e/a/UploaderResolve314;->restricted(Lorg/json/JSONObject;)Z

    move-result v3

    if-nez v3, :cond_61

    const-string v3, "owner"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->isNull(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_63

    const-string v3, "channel"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->isNull(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_63

    :cond_61
    const/4 v2, 0x1

    goto :goto_64

    :cond_63
    const/4 v2, 0x0

    :goto_64
    iput-boolean v2, p0, Le/e/a/UploaderResolve314;->fallback:Z
    :try_end_66
    .catch Ljava/lang/Exception; {:try_start_17 .. :try_end_66} :catch_69
    .catch Ljava/lang/LinkageError; {:try_start_17 .. :try_end_66} :catch_67

    goto :goto_85

    :catch_67
    nop

    goto :goto_85

    :catch_69
    move-exception v2

    instance-of v3, v2, Ljava/io/IOException;

    if-eqz v3, :cond_85

    invoke-virtual {v2}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object v2

    const-string v3, "HTTP 401"

    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_82

    const-string v3, "HTTP 403"

    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_83

    :cond_82
    const/4 v0, 0x1

    :cond_83
    iput-boolean v0, p0, Le/e/a/UploaderResolve314;->fallback:Z

    :cond_85
    :goto_85
    iget-object v0, p0, Le/e/a/UploaderResolve314;->task:Le/e/a/NetworkTask;

    invoke-virtual {v0}, Le/e/a/NetworkTask;->cancelled()Z

    move-result v0

    if-nez v0, :cond_92

    sget-object v0, Le/e/a/MultiTabs227;->MAIN:Landroid/os/Handler;

    invoke-virtual {v0, p0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    :cond_92
    return-void
.end method
