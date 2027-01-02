.class public final Lcom/google/android/patch/cameralooks/TomtePhotoViewer;
.super Ljava/lang/Object;

.field public static final KEY:Ljava/lang/String; = "pref_camera_photo_viewer"

.method private static imageProbe()Landroid/content/Intent;
    .locals 3

    new-instance v0, Landroid/content/Intent;
    const-string v1, "android.intent.action.VIEW"
    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    const-string v1, "content://media/external/images/media/0"
    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
    move-result-object v1
    const-string v2, "image/jpeg"
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->setDataAndType(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/Intent;
    return-object v0
.end method

.method public static populate(Landroidx/preference/ListPreference;)V
    .locals 8

    iget-object v0, p0, Landroidx/preference/Preference;->j:Landroid/content/Context;
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
    move-result-object v0

    invoke-static {}, Lcom/google/android/patch/cameralooks/TomtePhotoViewer;->imageProbe()Landroid/content/Intent;
    move-result-object v2
    const/high16 v3, 0x10000    # MATCH_DEFAULT_ONLY
    invoke-virtual {v0, v2, v3}, Landroid/content/pm/PackageManager;->queryIntentActivities(Landroid/content/Intent;I)Ljava/util/List;
    move-result-object v2

    new-instance v3, Landroid/content/pm/ResolveInfo$DisplayNameComparator;
    invoke-direct {v3, v0}, Landroid/content/pm/ResolveInfo$DisplayNameComparator;-><init>(Landroid/content/pm/PackageManager;)V
    new-instance v4, Ljava/util/ArrayList;
    invoke-direct {v4, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
    invoke-static {v4, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v2

    new-instance v3, Ljava/util/ArrayList;
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V
    new-instance v4, Ljava/util/ArrayList;
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V
    const-string v5, "Google Photos (default)"
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    const-string v5, ""
    invoke-virtual {v4, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    iput-object v5, p0, Landroidx/preference/Preference;->v:Ljava/lang/Object;

    :next
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z
    move-result v5
    if-eqz v5, :finish

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v5
    check-cast v5, Landroid/content/pm/ResolveInfo;
    iget-object v6, v5, Landroid/content/pm/ResolveInfo;->activityInfo:Landroid/content/pm/ActivityInfo;
    if-eqz v6, :next
    iget-boolean v7, v6, Landroid/content/pm/ActivityInfo;->exported:Z
    if-eqz v7, :next
    iget-object v6, v6, Landroid/content/pm/ActivityInfo;->packageName:Ljava/lang/String;
    if-eqz v6, :next

    invoke-virtual {v1, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v7
    if-nez v7, :next
    const-string v7, "com.google.android.GoogleCamera"
    invoke-virtual {v6, v7}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v7
    if-nez v7, :next
    const-string v7, "com.google.android.apps.photos"
    invoke-virtual {v7, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v7
    if-nez v7, :next
    invoke-virtual {v4, v6}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z
    move-result v7
    if-nez v7, :next

    invoke-virtual {v5, v0}, Landroid/content/pm/ResolveInfo;->loadLabel(Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;
    move-result-object v5
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    invoke-virtual {v4, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    goto :next

    :finish
    const/4 v0, 0x0
    new-array v0, v0, [Ljava/lang/CharSequence;
    invoke-virtual {v3, v0}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;
    move-result-object v1
    check-cast v1, [Ljava/lang/CharSequence;
    iput-object v1, p0, Landroidx/preference/ListPreference;->g:[Ljava/lang/CharSequence;
    invoke-virtual {v4, v0}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;
    move-result-object v0
    check-cast v0, [Ljava/lang/CharSequence;
    iput-object v0, p0, Landroidx/preference/ListPreference;->h:[Ljava/lang/CharSequence;
    return-void
.end method

.method public static selection(Landroid/app/Activity;)Ljava/lang/String;
    .locals 3

    sget-object v0, Lcom/google/android/patch/cameralooks/TomtePhotoViewer;->KEY:Ljava/lang/String;
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteInitHelper;->getPrefEntry(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v0
    instance-of v1, v0, Ljava/lang/String;
    if-eqz v1, :default
    check-cast v0, Ljava/lang/String;
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
    move-result v1
    if-nez v1, :default

    invoke-static {}, Lcom/google/android/patch/cameralooks/TomtePhotoViewer;->imageProbe()Landroid/content/Intent;
    move-result-object v1
    invoke-virtual {v1, v0}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
    invoke-virtual {p0}, Landroid/app/Activity;->getPackageManager()Landroid/content/pm/PackageManager;
    move-result-object v2
    invoke-virtual {v1, v2}, Landroid/content/Intent;->resolveActivity(Landroid/content/pm/PackageManager;)Landroid/content/ComponentName;
    move-result-object v1
    if-eqz v1, :default
    return-object v0

    :default
    const/4 v0, 0x0
    return-object v0
.end method
