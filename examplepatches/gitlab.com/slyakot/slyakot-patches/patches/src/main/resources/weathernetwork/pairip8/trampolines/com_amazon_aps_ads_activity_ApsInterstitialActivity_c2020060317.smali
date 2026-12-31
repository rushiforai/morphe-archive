    invoke-static {p0, p1}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->onCreate$VFPdBZam(Landroid/app/Activity;Landroid/os/Bundle;)V
    :try_start_0
    invoke-static {p0}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->initActivity$fYIpOTCI(Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;)V
    sget-object p1, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->adViewRefPassed:Ljava/lang/ref/WeakReference;
    if-eqz p1, :cond_1
    if-nez p1, :cond_0
    const/4 p1, 0x0
    goto :goto_0
    :cond_0
    invoke-static {p1}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->get$rKTHbeyS(Ljava/lang/ref/Reference;)Ljava/lang/Object;
    move-result-object p1
    check-cast p1, Lcom/amazon/aps/ads/ApsAdView;
    :goto_0
    invoke-static {p0, p1}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->handleApsAdView$02EZeZaf(Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;Lcom/amazon/aps/ads/ApsAdView;)V
    return-void
    :catch_0
    move-exception p1
    goto :goto_1
    :cond_1
    sget-object p1, Lcom/amazon/aps/shared/analytics/APSEventSeverity;->FATAL:Lcom/amazon/aps/shared/analytics/APSEventSeverity;
    sget-object v0, Lcom/amazon/aps/shared/analytics/APSEventType;->EXCEPTION:Lcom/amazon/aps/shared/analytics/APSEventType;
    const-string v1, "Fail to create ApsInterstitialActivity as the ad view is null"
    invoke-static {p1, v0, v1}, Lcom/amazon/aps/shared/APSAnalytics;->logEvent(Lcom/amazon/aps/shared/analytics/APSEventSeverity;Lcom/amazon/aps/shared/analytics/APSEventType;Ljava/lang/String;)V
    invoke-static {p0}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->finish$jFJnyv7e(Landroid/app/Activity;)V
    :try_end_0
    return-void
    :goto_1
    sget-object v0, Lcom/amazon/aps/shared/analytics/APSEventSeverity;->FATAL:Lcom/amazon/aps/shared/analytics/APSEventSeverity;
    sget-object v1, Lcom/amazon/aps/shared/analytics/APSEventType;->EXCEPTION:Lcom/amazon/aps/shared/analytics/APSEventType;
    const-string v2, "Fail to create ApsInterstitialActivity"
    invoke-static {v0, v1, v2, p1}, Lcom/amazon/aps/shared/APSAnalytics;->logEvent(Lcom/amazon/aps/shared/analytics/APSEventSeverity;Lcom/amazon/aps/shared/analytics/APSEventType;Ljava/lang/String;Ljava/lang/Exception;)V
    invoke-static {p0}, Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;->finish$2QpdYTRT(Landroid/app/Activity;)V
    return-void
