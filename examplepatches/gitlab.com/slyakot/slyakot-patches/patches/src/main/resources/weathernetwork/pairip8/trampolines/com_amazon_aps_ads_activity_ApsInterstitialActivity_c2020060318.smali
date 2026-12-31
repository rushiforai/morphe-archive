    :try_start_0
    sget v0, Lcom/amazon/aps/ads/R$id;->inter_container:I
    invoke-static {p0, v0}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->findViewById$WcXAN5MW(Landroid/app/Activity;I)Landroid/view/View;
    move-result-object v0
    check-cast v0, Landroid/widget/RelativeLayout;
    const/4 v1, 0x0
    if-nez v0, :cond_0
    goto :goto_1
    :cond_0
    iget-object v2, p0, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->apsAdViewRef:Ljava/lang/ref/WeakReference;
    if-nez v2, :cond_1
    move-object v2, v1
    goto :goto_0
    :cond_1
    invoke-static {v2}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->get$ibtsCeDk(Ljava/lang/ref/Reference;)Ljava/lang/Object;
    move-result-object v2
    check-cast v2, Lcom/amazon/aps/ads/ApsAdView;
    :goto_0
    invoke-static {v0, v2}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->removeView$WPJnSf6L(Landroid/view/ViewGroup;Landroid/view/View;)V
    :goto_1
    iget-object v0, p0, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->apsAdViewRef:Ljava/lang/ref/WeakReference;
    if-nez v0, :cond_2
    goto :goto_3
    :cond_2
    invoke-static {v0}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->get$V161ODM5(Ljava/lang/ref/Reference;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lcom/amazon/aps/ads/ApsAdView;
    if-nez v0, :cond_3
    goto :goto_2
    :cond_3
    const-string v2, "window.mraid.close();"
    invoke-static {v0, v2, v1}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->evaluateJavascript$I9okItTC(Landroid/webkit/WebView;Ljava/lang/String;Landroid/webkit/ValueCallback;)V
    :goto_2
    invoke-static {p0}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->clean$aPTroI0A(Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;)V
    :try_end_0
    goto :goto_3
    :catch_0
    move-exception v0
    sget-object v1, Lcom/amazon/aps/shared/analytics/APSEventSeverity;->FATAL:Lcom/amazon/aps/shared/analytics/APSEventSeverity;
    sget-object v2, Lcom/amazon/aps/shared/analytics/APSEventType;->EXCEPTION:Lcom/amazon/aps/shared/analytics/APSEventType;
    const-string v3, "Failed to remove DTBAdView on Activity Destroy"
    invoke-static {v1, v2, v3, v0}, Lcom/amazon/aps/shared/APSAnalytics;->logEvent(Lcom/amazon/aps/shared/analytics/APSEventSeverity;Lcom/amazon/aps/shared/analytics/APSEventType;Ljava/lang/String;Ljava/lang/Exception;)V
    :goto_3
    invoke-static {p0}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->onDestroy$ogshVYPK(Landroid/app/Activity;)V
    return-void
