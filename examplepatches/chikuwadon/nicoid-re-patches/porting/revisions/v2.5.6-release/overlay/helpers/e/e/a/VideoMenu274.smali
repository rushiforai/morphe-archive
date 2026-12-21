.class final Le/e/a/VideoMenu274;
.super Ljava/lang/Object;
.source "VideoMenu274.java"

# interfaces
.implements Ljava/lang/Runnable;


# static fields
.field private static final POPUP:I = 0x9

.field private static final REMOVE_CONTEXTUAL:I = 0x46b9

.field private static final REMOVE_MYLIST:I = 0x46e0


# instance fields
.field private historyAdapter257:Le/e/a/b0;

.field private historyKind257:I

.field private historyRow257:Ljava/lang/Object;

.field private historyVideo257:Ljava/lang/String;


# direct methods
.method private constructor <init>()V
    .registers 1

    .line 17
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static addHistoryMylist257(Landroid/view/Menu;Ljava/util/List;Le/e/a/b0;Ljava/lang/Object;Ljava/lang/String;I)V
    .registers 11

    iget-object v0, p2, Le/e/a/b0;->d:Landroid/app/Activity;

    const-string v1, ""

    invoke-static {v0, p5, v1}, Le/e/a/VideoTitleOverrides;->actionLabel(Landroid/content/Context;ILjava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v0

    const/4 v1, 0x0

    invoke-interface {p0, v1, p5, v1, v0}, Landroid/view/Menu;->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;

    move-result-object v0

    new-instance v1, Le/e/a/VideoMenu274;

    invoke-direct {v1}, Le/e/a/VideoMenu274;-><init>()V

    iput-object p2, v1, Le/e/a/VideoMenu274;->historyAdapter257:Le/e/a/b0;

    iput-object p3, v1, Le/e/a/VideoMenu274;->historyRow257:Ljava/lang/Object;

    iput-object p4, v1, Le/e/a/VideoMenu274;->historyVideo257:Ljava/lang/String;

    iput p5, v1, Le/e/a/VideoMenu274;->historyKind257:I

    new-instance v2, Le/e/a/ListActions$Action;

    invoke-direct {v2, v0, v1}, Le/e/a/ListActions$Action;-><init>(Landroid/view/MenuItem;Ljava/lang/Runnable;)V

    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    return-void
.end method

.method public static bindHistoryMylist257(Le/e/a/b0;Le/e/a/b1;)V
    .registers 3

    invoke-static {p0}, Le/e/a/VideoMenu274;->historyMode257(Le/e/a/b0;)Z

    move-result v0

    if-nez v0, :cond_0

    const/4 p1, 0x0

    :cond_0
    iput-object p1, p0, Le/e/a/b0;->historyMylist257:Le/e/a/b1;

    return-void
.end method

.method private static historyMode257(Le/e/a/b0;)Z
    .registers 3

    iget v0, p0, Le/e/a/b0;->e:I

    const/4 v1, 0x4

    if-eq v0, v1, :cond_0

    const/16 v1, 0x8

    if-ne v0, v1, :cond_1

    :cond_0
    const/4 v0, 0x1

    return v0

    :cond_1
    const/4 v0, 0x0

    return v0
.end method

.method static historyMylist257(Landroid/view/Menu;Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)V
    .registers 11

    instance-of v0, p2, Le/e/a/b0$a;

    if-eqz v0, :cond_3

    check-cast p2, Le/e/a/b0$a;

    iget-object v2, p2, Le/e/a/b0$a;->e:Le/e/a/b0;

    invoke-static {v2}, Le/e/a/VideoMenu274;->historyMode257(Le/e/a/b0;)Z

    move-result v0

    if-eqz v0, :cond_3

    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :cond_0
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_2

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Le/e/a/ListActions$Action;

    iget v1, v1, Le/e/a/ListActions$Action;->id:I

    const/16 v3, 0x8

    if-eq v1, v3, :cond_1

    const/16 v3, 0x46e4

    if-ne v1, v3, :cond_0

    :cond_1
    invoke-interface {v0}, Ljava/util/Iterator;->remove()V

    invoke-interface {p0, v1}, Landroid/view/Menu;->removeItem(I)V

    goto :goto_0

    :cond_2
    invoke-static {p3}, Le/e/a/VideoMenu274;->historyVideoId257(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v4

    if-eqz v4, :cond_3

    invoke-static {v2, p3}, Le/e/a/VideoMenu274;->historyService257(Le/e/a/b0;Ljava/lang/Object;)Le/e/a/b1;

    move-result-object v0

    if-eqz v0, :cond_3

    move-object v0, p0

    move-object v1, p1

    move-object v3, p3

    const/16 v5, 0x8

    invoke-static/range {v0 .. v5}, Le/e/a/VideoMenu274;->addHistoryMylist257(Landroid/view/Menu;Ljava/util/List;Le/e/a/b0;Ljava/lang/Object;Ljava/lang/String;I)V

    const/16 v5, 0x46e4

    invoke-static/range {v0 .. v5}, Le/e/a/VideoMenu274;->addHistoryMylist257(Landroid/view/Menu;Ljava/util/List;Le/e/a/b0;Ljava/lang/Object;Ljava/lang/String;I)V

    :cond_3
    return-void
.end method

.method private static historyService257(Le/e/a/b0;Ljava/lang/Object;)Le/e/a/b1;
    .registers 7

    const/4 v0, 0x0

    invoke-static {p0}, Le/e/a/VideoMenu274;->historyMode257(Le/e/a/b0;)Z

    move-result v1

    if-eqz v1, :cond_0

    iget-object v1, p0, Le/e/a/b0;->historyMylist257:Le/e/a/b1;

    if-eqz v1, :cond_0

    iget-object v2, v1, Le/e/a/b1;->c:Le/e/a/l3/l;

    instance-of v3, v2, Lcom/sauzask/nicoid/NicoidVideoListFragment;

    if-eqz v3, :cond_0

    check-cast v2, Lcom/sauzask/nicoid/NicoidVideoListFragment;

    iget-object v3, v2, Lcom/sauzask/nicoid/NicoidVideoListFragment;->p0:Le/e/a/b0;

    if-ne v3, p0, :cond_0

    iget-object v3, v2, Lcom/sauzask/nicoid/NicoidVideoListFragment;->Z:Landroid/view/View;

    if-eqz v3, :cond_0

    iget-object v4, v2, Landroidx/fragment/app/Fragment;->H:Landroid/view/View;

    if-ne v3, v4, :cond_0

    invoke-virtual {v3}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v3

    if-eqz v3, :cond_0

    iget-object v2, v2, Lcom/sauzask/nicoid/NicoidVideoListFragment;->o0:Landroid/app/Activity;

    if-eqz v2, :cond_0

    iget-object v3, p0, Le/e/a/b0;->d:Landroid/app/Activity;

    if-ne v3, v2, :cond_0

    iget-object v3, v1, Le/e/a/b1;->b:Landroid/app/Activity;

    if-ne v3, v2, :cond_0

    invoke-virtual {v2}, Landroid/app/Activity;->isFinishing()Z

    move-result v3

    if-nez v3, :cond_0

    invoke-virtual {v2}, Landroid/app/Activity;->isDestroyed()Z

    move-result v3

    if-nez v3, :cond_0

    iget-object v3, p0, Le/e/a/b0;->b:Ljava/util/ArrayList;

    if-eqz v3, :cond_0

    invoke-virtual {v3, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_0

    invoke-static {v2}, Le/e/a/v0;->d(Landroid/content/Context;)Z

    move-result v3

    if-eqz v3, :cond_0

    invoke-static {v2}, Le/e/a/SessionCookies194;->hasSession257(Landroid/content/Context;)Z

    move-result v3

    if-eqz v3, :cond_0

    return-object v1

    :cond_0
    return-object v0
.end method

.method private static historyVideoId257(Ljava/lang/Object;)Ljava/lang/String;
    .registers 4

    instance-of v0, p0, Le/e/a/x1;

    if-eqz v0, :cond_1

    const-string v0, "videourl"

    invoke-static {p0, v0}, Le/e/a/ListActions;->value(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    if-eqz v0, :cond_1

    const-string v1, "https://www.nicovideo.jp/watch/"

    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v2

    if-nez v2, :cond_0

    const-string v1, "http://www.nicovideo.jp/watch/"

    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v2

    if-nez v2, :cond_0

    const-string v1, "https://www.nicovideo.jp/shorts/"

    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_1

    :cond_0
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v2

    invoke-virtual {v0, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v0

    const-string v1, "(?:sm|so|nm|ss)?[0-9]+(?:[?#].*)?"

    invoke-virtual {v0, v1}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_1

    invoke-static {v0}, Le/e/a/HistoryRules;->id(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    if-eqz v0, :cond_1

    const-string v1, "(?:sm|so|nm|ss)?[0-9]+"

    invoke-virtual {v0, v1}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_1

    return-object v0

    :cond_1
    const/4 v0, 0x0

    return-object v0
.end method

.method static synthetic lambda$0(Le/e/a/ListActions$Action;)Z
    .registers 2

    .line 31
    iget p0, p0, Le/e/a/ListActions$Action;->id:I

    const/16 v0, 0x46b9

    if-ne p0, v0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method static synthetic lambda$1(ZLandroid/content/SharedPreferences;ZLe/e/a/ListActions$Action;)Z
    .registers 6

    const/4 v0, 0x1

    if-eqz p0, :cond_0

    .line 34
    iget p0, p3, Le/e/a/ListActions$Action;->id:I

    const/16 v1, 0x46e0

    if-eq p0, v1, :cond_1

    .line 35
    :cond_0
    iget p0, p3, Le/e/a/ListActions$Action;->id:I

    invoke-static {p0, p2}, Le/e/a/VideoMenu274;->settingId(IZ)I

    move-result p0

    invoke-static {p0}, Le/e/a/MenuOptions119;->key(I)Ljava/lang/String;

    move-result-object p0

    invoke-interface {p1, p0, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p0

    if-eqz p0, :cond_1

    const/4 p0, 0x0

    return p0

    :cond_1
    return v0
.end method

.method static synthetic lambda$2(Ljava/util/Map;ZLe/e/a/ListActions$Action;Le/e/a/ListActions$Action;)I
    .registers 5

    .line 37
    iget p2, p2, Le/e/a/ListActions$Action;->id:I

    invoke-static {p2, p1}, Le/e/a/VideoMenu274;->settingId(IZ)I

    move-result p2

    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p2

    const v0, 0x7fffffff

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    invoke-interface {p0, p2, v0}, Ljava/util/Map;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    .line 38
    iget p3, p3, Le/e/a/ListActions$Action;->id:I

    invoke-static {p3, p1}, Le/e/a/VideoMenu274;->settingId(IZ)I

    move-result p1

    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    invoke-interface {p0, p1, v0}, Ljava/util/Map;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Ljava/lang/Integer;

    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    move-result p0

    .line 36
    invoke-static {p2, p0}, Ljava/lang/Integer;->compare(II)I

    move-result p0

    return p0
.end method

.method static synthetic lambda$3(Le/e/a/ListActions$Action;Landroid/view/MenuItem;)Z
    .registers 2

    .line 45
    iget-boolean p1, p0, Le/e/a/ListActions$Action;->enabled:Z

    if-eqz p1, :cond_0

    iget-object p1, p0, Le/e/a/ListActions$Action;->run:Ljava/lang/Runnable;

    if-eqz p1, :cond_0

    iget-object p0, p0, Le/e/a/ListActions$Action;->run:Ljava/lang/Runnable;

    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    :cond_0
    const/4 p0, 0x1

    return p0
.end method

.method static nativeId(Landroid/view/MenuItem;)I
    .registers 3

    invoke-interface {p0}, Landroid/view/MenuItem;->getItemId()I

    move-result v0

    const/4 v1, 0x7

    if-ne v0, v1, :cond_0

    const/16 v0, 0x9

    return v0

    :cond_0
    const/16 v1, 0x9

    if-ne v0, v1, :cond_2

    invoke-interface {p0}, Landroid/view/MenuItem;->getOrder()I

    move-result p0

    const/4 v1, 0x5

    if-ne p0, v1, :cond_1

    const/16 v0, 0x46e4

    return v0

    :cond_1
    const/4 v0, 0x7

    :cond_2
    return v0
.end method

.method static publish(Landroid/view/Menu;Ljava/util/List;Landroid/app/Activity;)V
    .registers 10
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/view/Menu;",
            "Ljava/util/List<",
            "Le/e/a/ListActions$Action;",
            ">;",
            "Landroid/app/Activity;",
            ")V"
        }
    .end annotation

    .line 26
    invoke-static {p2}, Le/e/a/MenuOptions119;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    .line 27
    invoke-static {p2}, Le/e/a/MenuEditor120;->order(Landroid/content/Context;)Ljava/util/List;

    move-result-object v1

    .line 28
    new-instance v2, Ljava/util/HashMap;

    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    const/4 v3, 0x0

    move v4, v3

    .line 29
    :goto_0
    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v5

    if-lt v4, v5, :cond_4

    .line 30
    invoke-static {p2}, Le/e/a/AccountRemoval227;->kind(Landroid/app/Activity;)I

    move-result p2

    const/4 v1, 0x1

    if-lez p2, :cond_0

    move p2, v1

    goto :goto_1

    :cond_0
    move p2, v3

    :goto_1
    if-eqz p2, :cond_1

    .line 31
    invoke-interface {p1}, Ljava/util/List;->stream()Ljava/util/stream/Stream;

    move-result-object v4

    new-instance v5, Le/e/a/VideoMenu274$0;

    invoke-direct {v5}, Le/e/a/VideoMenu274$0;-><init>()V

    invoke-interface {v4, v5}, Ljava/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    move-result v4

    if-nez v4, :cond_2

    :cond_1
    move v1, v3

    .line 34
    :cond_2
    new-instance v4, Le/e/a/VideoMenu274$1;

    invoke-direct {v4, v1, v0, p2}, Le/e/a/VideoMenu274$1;-><init>(ZLandroid/content/SharedPreferences;Z)V

    invoke-interface {p1, v4}, Ljava/util/List;->removeIf(Ljava/util/function/Predicate;)Z

    .line 36
    new-instance v0, Le/e/a/VideoMenu274$2;

    invoke-direct {v0, v2, p2}, Le/e/a/VideoMenu274$2;-><init>(Ljava/util/Map;Z)V

    invoke-interface {p1, v0}, Ljava/util/List;->sort(Ljava/util/Comparator;)V

    .line 40
    invoke-interface {p0}, Landroid/view/Menu;->clear()V

    move p2, v3

    .line 41
    :goto_2
    invoke-interface {p1}, Ljava/util/List;->size()I

    move-result v0

    if-lt p2, v0, :cond_3

    return-void

    .line 42
    :cond_3
    invoke-interface {p1, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Le/e/a/ListActions$Action;

    .line 43
    iget v1, v0, Le/e/a/ListActions$Action;->id:I

    iget-object v2, v0, Le/e/a/ListActions$Action;->title:Ljava/lang/String;

    invoke-interface {p0, v3, v1, p2, v2}, Landroid/view/Menu;->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;

    move-result-object v1

    iget-boolean v2, v0, Le/e/a/ListActions$Action;->enabled:Z

    invoke-interface {v1, v2}, Landroid/view/MenuItem;->setEnabled(Z)Landroid/view/MenuItem;

    move-result-object v1

    .line 44
    new-instance v2, Le/e/a/VideoMenu274$3;

    invoke-direct {v2, v0}, Le/e/a/VideoMenu274$3;-><init>(Le/e/a/ListActions$Action;)V

    invoke-interface {v1, v2}, Landroid/view/MenuItem;->setOnMenuItemClickListener(Landroid/view/MenuItem$OnMenuItemClickListener;)Landroid/view/MenuItem;

    add-int/lit8 p2, p2, 0x1

    goto :goto_2

    .line 29
    :cond_4
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Integer;

    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    invoke-interface {v2, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    add-int/lit8 v4, v4, 0x1

    goto :goto_0
.end method

.method private static settingId(IZ)I
    .registers 2

    if-eqz p1, :cond_0

    const/16 p1, 0x46b9

    if-ne p0, p1, :cond_0

    const/16 p0, 0x46e0

    :cond_0
    return p0
.end method


# virtual methods
.method public run()V
    .registers 6

    iget-object v0, p0, Le/e/a/VideoMenu274;->historyAdapter257:Le/e/a/b0;

    iget-object v1, p0, Le/e/a/VideoMenu274;->historyRow257:Ljava/lang/Object;

    iget-object v2, p0, Le/e/a/VideoMenu274;->historyVideo257:Ljava/lang/String;

    if-eqz v0, :cond_1

    if-eqz v2, :cond_1

    invoke-static {v1}, Le/e/a/VideoMenu274;->historyVideoId257(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_1

    invoke-static {v0, v1}, Le/e/a/VideoMenu274;->historyService257(Le/e/a/b0;Ljava/lang/Object;)Le/e/a/b1;

    move-result-object v0

    if-eqz v0, :cond_1

    iget v1, p0, Le/e/a/VideoMenu274;->historyKind257:I

    const/16 v3, 0x8

    if-ne v1, v3, :cond_0

    invoke-virtual {v0, v2}, Le/e/a/b1;->a(Ljava/lang/String;)V

    return-void

    :cond_0
    const/16 v3, 0x46e4

    if-ne v1, v3, :cond_1

    invoke-virtual {v0, v2}, Le/e/a/b1;->b(Ljava/lang/String;)V

    :cond_1
    return-void
.end method
