.class public Lorg/telegram/messenger/AntiDeleteHelper;
.super Ljava/lang/Object;

.field public static allowDelete:Z
.field public static deletedIds:Ljava/util/HashSet;
.field public static prefsLoaded:Z
.field private static msgField:Ljava/lang/reflect/Field;
.field private static cellMsgObjField:Ljava/lang/reflect/Field;

.method private static getContext()Landroid/content/Context;
    .registers 4

    const/4 v0, 0x0
    :try_start_0
    const-string v1, "android.app.ActivityThread"
    invoke-static {v1}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;
    move-result-object v1
    const-string v2, "currentApplication"
    const/4 v3, 0x0
    new-array v3, v3, [Ljava/lang/Class;
    invoke-virtual {v1, v2, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;
    move-result-object v1
    const/4 v2, 0x0
    new-array v2, v2, [Ljava/lang/Object;
    invoke-virtual {v1, v0, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Landroid/content/Context;
    return-object v1
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-object v0
.end method

.method private static extractMessage(Ljava/lang/Object;)Lorg/telegram/tgnet/TLRPC$Message;
    .registers 7

    const/4 v0, 0x0
    if-nez p0, :cond_check
    return-object v0

    :cond_check
    :try_start_0
    sget-object v1, Lorg/telegram/messenger/AntiDeleteHelper;->msgField:Ljava/lang/reflect/Field;
    if-nez v1, :cond_get

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v1
    invoke-virtual {v1}, Ljava/lang/Class;->getDeclaredFields()[Ljava/lang/reflect/Field;
    move-result-object v1
    array-length v2, v1
    const/4 v3, 0x0

    :loop_fields
    if-ge v3, v2, :cond_get
    aget-object v4, v1, v3
    invoke-virtual {v4}, Ljava/lang/reflect/Field;->getType()Ljava/lang/Class;
    move-result-object v5
    const-class v0, Lorg/telegram/tgnet/TLRPC$Message;
    if-ne v5, v0, :next_field

    const/4 v0, 0x1
    invoke-virtual {v4, v0}, Ljava/lang/reflect/Field;->setAccessible(Z)V
    sput-object v4, Lorg/telegram/messenger/AntiDeleteHelper;->msgField:Ljava/lang/reflect/Field;
    goto :cond_get

    :next_field
    add-int/lit8 v3, v3, 0x1
    const/4 v0, 0x0
    goto :loop_fields

    :cond_get
    sget-object v1, Lorg/telegram/messenger/AntiDeleteHelper;->msgField:Ljava/lang/reflect/Field;
    if-eqz v1, :cond_ret
    invoke-virtual {v1, p0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Lorg/telegram/tgnet/TLRPC$Message;
    return-object v1
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_ret
    const/4 v0, 0x0
    return-object v0
.end method

.method public static colorDeletedFromCell(Ljava/lang/CharSequence;Ljava/lang/Object;)Ljava/lang/CharSequence;
    .registers 9

    if-eqz p0, :cond_ret
    if-eqz p1, :cond_ret

    :try_start_0
    sget-object v0, Lorg/telegram/messenger/AntiDeleteHelper;->cellMsgObjField:Ljava/lang/reflect/Field;
    if-nez v0, :cond_get_cell

    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/Class;->getDeclaredFields()[Ljava/lang/reflect/Field;
    move-result-object v0
    array-length v1, v0
    const/4 v2, 0x0

    :loop_cell_fields
    if-ge v2, v1, :cond_get_cell
    aget-object v3, v0, v2
    invoke-virtual {v3}, Ljava/lang/reflect/Field;->getType()Ljava/lang/Class;
    move-result-object v4
    invoke-virtual {v4}, Ljava/lang/Class;->isPrimitive()Z
    move-result v5
    if-nez v5, :next_cell_field

    invoke-virtual {v4}, Ljava/lang/Class;->getName()Ljava/lang/String;
    move-result-object v4
    const-string v5, "android."
    invoke-virtual {v4, v5}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v5
    if-nez v5, :next_cell_field

    const-string v5, "java."
    invoke-virtual {v4, v5}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v4
    if-nez v4, :next_cell_field

    const/4 v4, 0x1
    invoke-virtual {v3, v4}, Ljava/lang/reflect/Field;->setAccessible(Z)V
    invoke-virtual {v3, p1}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v5
    if-eqz v5, :next_cell_field

    invoke-static {v5}, Lorg/telegram/messenger/AntiDeleteHelper;->extractMessage(Ljava/lang/Object;)Lorg/telegram/tgnet/TLRPC$Message;
    move-result-object v6
    if-eqz v6, :next_cell_field

    sput-object v3, Lorg/telegram/messenger/AntiDeleteHelper;->cellMsgObjField:Ljava/lang/reflect/Field;
    goto :cond_get_cell

    :next_cell_field
    add-int/lit8 v2, v2, 0x1
    goto :loop_cell_fields

    :cond_get_cell
    sget-object v0, Lorg/telegram/messenger/AntiDeleteHelper;->cellMsgObjField:Ljava/lang/reflect/Field;
    if-eqz v0, :cond_ret
    invoke-virtual {v0, p1}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    if-eqz v0, :cond_ret
    invoke-static {p0, v0}, Lorg/telegram/messenger/AntiDeleteHelper;->colorDeleted(Ljava/lang/CharSequence;Ljava/lang/Object;)Ljava/lang/CharSequence;
    move-result-object v0
    return-object v0
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_ret
    return-object p0
.end method

.method private static ensureLoaded()V
    .registers 6

    sget-object v0, Lorg/telegram/messenger/AntiDeleteHelper;->deletedIds:Ljava/util/HashSet;
    if-nez v0, :has_set
    new-instance v0, Ljava/util/HashSet;
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V
    sput-object v0, Lorg/telegram/messenger/AntiDeleteHelper;->deletedIds:Ljava/util/HashSet;

    :has_set
    sget-boolean v1, Lorg/telegram/messenger/AntiDeleteHelper;->prefsLoaded:Z
    if-nez v1, :ret
    const/4 v1, 0x1
    sput-boolean v1, Lorg/telegram/messenger/AntiDeleteHelper;->prefsLoaded:Z

    invoke-static {}, Lorg/telegram/messenger/AntiDeleteHelper;->getContext()Landroid/content/Context;
    move-result-object v1
    if-eqz v1, :ret

    const-string v2, "anti_delete_prefs"
    const/4 v3, 0x0
    invoke-virtual {v1, v2, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v1

    const-string v2, "ids_str_v2"
    const-string v3, ""
    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2

    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
    move-result v4
    if-eqz v4, :parse_ids

    const-string v2, "ids_str"
    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
    move-result v3
    if-nez v3, :ret

    invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
    move-result-object v1
    const-string v3, "ids_str_v2"
    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;
    move-result-object v1
    const-string v3, "ids_str"
    invoke-interface {v1, v3}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;
    move-result-object v1
    invoke-interface {v1}, Landroid/content/SharedPreferences$Editor;->apply()V

    :parse_ids
    const-string v1, ","
    invoke-static {v2, v1}, Landroid/text/TextUtils;->split(Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;
    move-result-object v1
    array-length v2, v1

    :loop_split
    if-lez v2, :ret
    add-int/lit8 v2, v2, -0x1
    aget-object v3, v1, v2
    const-string v4, "_"
    invoke-virtual {v3, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v4
    if-eqz v4, :loop_split
    invoke-virtual {v0, v3}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
    goto :loop_split

    :ret
    return-void
.end method

.method public static addDeleted(JLjava/util/ArrayList;)V
    .registers 9

    if-eqz p2, :cond_ret
    invoke-virtual {p2}, Ljava/util/ArrayList;->isEmpty()Z
    move-result v0
    if-nez v0, :cond_ret

    invoke-static {}, Lorg/telegram/messenger/AntiDeleteHelper;->ensureLoaded()V
    sget-object v0, Lorg/telegram/messenger/AntiDeleteHelper;->deletedIds:Ljava/util/HashSet;
    invoke-virtual {v0}, Ljava/util/HashSet;->size()I
    move-result v1
    const/16 v2, 0xbb8
    if-le v1, v2, :skip_trim
    invoke-virtual {v0}, Ljava/util/HashSet;->clear()V

    :skip_trim
    const-wide/16 v1, 0x0
    cmp-long v3, p0, v1
    if-gez v3, :not_channel
    neg-long p0, p0
    const-wide v1, 0xe8d4a51000L
    cmp-long v3, p0, v1
    if-lez v3, :norm_done
    sub-long/2addr p0, v1
    goto :norm_done

    :not_channel
    move-wide p0, v1
    :norm_done
    invoke-virtual {p2}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
    move-result-object v1

    :loop_it
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
    move-result v2
    if-eqz v2, :save_prefs
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v2
    instance-of v3, v2, Ljava/lang/Integer;
    if-eqz v3, :loop_it

    new-instance v3, Ljava/lang/StringBuilder;
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v3, p0, p1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;
    const-string v4, "_"
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v2
    invoke-virtual {v0, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
    goto :loop_it

    :save_prefs
    invoke-static {}, Lorg/telegram/messenger/AntiDeleteHelper;->getContext()Landroid/content/Context;
    move-result-object v1
    if-eqz v1, :cond_ret

    const-string v2, "anti_delete_prefs"
    const/4 v3, 0x0
    invoke-virtual {v1, v2, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v1
    invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
    move-result-object v1
    const-string v2, ","
    invoke-static {v2, v0}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;
    move-result-object v0
    const-string v2, "ids_str_v2"
    invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;
    move-result-object v0
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    :cond_ret
    return-void
.end method

.method public static colorDeleted(Ljava/lang/CharSequence;Ljava/lang/Object;)Ljava/lang/CharSequence;
    .registers 7

    if-eqz p0, :cond_ret
    if-eqz p1, :cond_ret

    invoke-static {p1}, Lorg/telegram/messenger/AntiDeleteHelper;->extractMessage(Ljava/lang/Object;)Lorg/telegram/tgnet/TLRPC$Message;
    move-result-object v0
    if-eqz v0, :cond_ret

    invoke-static {}, Lorg/telegram/messenger/AntiDeleteHelper;->ensureLoaded()V
    sget-object v1, Lorg/telegram/messenger/AntiDeleteHelper;->deletedIds:Ljava/util/HashSet;

    const-wide/16 v2, 0x0
    iget-object v4, v0, Lorg/telegram/tgnet/TLRPC$Message;->peer_id:Lorg/telegram/tgnet/TLRPC$Peer;
    if-eqz v4, :build_key
    iget-wide v2, v4, Lorg/telegram/tgnet/TLRPC$Peer;->channel_id:J

    :build_key
    new-instance v4, Ljava/lang/StringBuilder;
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v4, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;
    const-string v2, "_"
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    iget v0, v0, Lorg/telegram/tgnet/TLRPC$Message;->id:I
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0

    invoke-virtual {v1, v0}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :cond_ret

    new-instance v0, Landroid/text/SpannableStringBuilder;
    const-string v1, "удалено · "
    invoke-direct {v0, v1}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    new-instance v1, Landroid/text/style/ForegroundColorSpan;
    const v2, -0x10000
    invoke-direct {v1, v2}, Landroid/text/style/ForegroundColorSpan;-><init>(I)V

    const/4 v2, 0x0
    const/16 v3, 0xa
    const/16 v4, 0x21
    invoke-virtual {v0, v1, v2, v3, v4}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    new-instance v1, Landroid/text/style/BackgroundColorSpan;
    const v2, -0x7f7f80
    invoke-direct {v1, v2}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    const/4 v2, 0x0
    const/16 v3, 0xa
    const/16 v4, 0x21
    invoke-virtual {v0, v1, v2, v3, v4}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V
    invoke-virtual {v0, p0}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;
    return-object v0

    :cond_ret
    return-object p0
.end method
