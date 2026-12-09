.method public static a(Lorg/json/JSONObject;Landroid/content/Context;)I
    .registers 6

    :try_start_0
    const/4 v0, 0x1
    invoke-static {v0, p1}, Le/e/a/v0;->a(ILandroid/content/Context;)Lorg/json/JSONArray;
    move-result-object v1
    invoke-static {p1}, Le/e/a/HistoryLimit120;->configuredLimit(Landroid/content/Context;)I
    move-result v2
    invoke-static {v1, p0, v2}, Le/e/a/HistoryLimit120;->merge(Lorg/json/JSONArray;Lorg/json/JSONObject;I)Lorg/json/JSONArray;
    move-result-object v1
    invoke-static {v0, v1, p1}, Le/e/a/v0;->a(ILorg/json/JSONArray;Landroid/content/Context;)I
    move-result v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return v0

    :catch_0
    move-exception v0
    invoke-virtual {v0}, Ljava/lang/Exception;->printStackTrace()V
    const/4 v0, 0x0
    return v0
.end method
