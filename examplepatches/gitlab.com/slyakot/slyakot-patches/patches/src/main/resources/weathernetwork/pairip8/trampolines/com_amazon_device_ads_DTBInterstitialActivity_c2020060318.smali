    :try_start_0
    sget v0, Lcom/amazon/aps/ads/R$id;->inter_container:I
    invoke-static {p0, v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->findViewById$O9PEDQMc(Landroid/app/Activity;I)Landroid/view/View;
    move-result-object v0
    check-cast v0, Landroid/widget/RelativeLayout;
    if-eqz v0, :cond_0
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$w0S8N97R(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v1
    invoke-static {v0, v1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->removeView$mIFnbeVh(Landroid/view/ViewGroup;Landroid/view/View;)V
    goto :goto_0
    :catch_0
    move-exception v0
    goto :goto_1
    :cond_0
    :goto_0
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$UxQnvgMv(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v0
    if-eqz v0, :cond_1
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$V0l4UfxN(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v0
    const-string v1, "window.mraid.close();"
    const/4 v2, 0x0
    invoke-static {v0, v1, v2}, Lcom/amazon/device/ads/DTBInterstitialActivity;->evaluateJavascript$3lKGvjvd(Landroid/webkit/WebView;Ljava/lang/String;Landroid/webkit/ValueCallback;)V
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->cleanup$ACNg947L(Lcom/amazon/device/ads/DTBInterstitialActivity;)V
    :try_end_0
    goto :goto_2
    :goto_1
    sget-object v1, Lcom/amazon/aps/shared/analytics/APSEventSeverity;->FATAL:Lcom/amazon/aps/shared/analytics/APSEventSeverity;
    sget-object v2, Lcom/amazon/aps/shared/analytics/APSEventType;->EXCEPTION:Lcom/amazon/aps/shared/analytics/APSEventType;
    const-string v3, "Failed to remove DTBAdView on Activity Destroy"
    invoke-static {v1, v2, v3, v0}, Lcom/amazon/aps/shared/APSAnalytics;->logEvent(Lcom/amazon/aps/shared/analytics/APSEventSeverity;Lcom/amazon/aps/shared/analytics/APSEventType;Ljava/lang/String;Ljava/lang/Exception;)V
    :cond_1
    :goto_2
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->onDestroy$rUdIHuki(Landroid/app/Activity;)V
    return-void
