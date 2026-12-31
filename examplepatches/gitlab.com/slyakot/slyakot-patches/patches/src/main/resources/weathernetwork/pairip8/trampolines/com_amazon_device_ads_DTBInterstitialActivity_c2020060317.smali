    invoke-static {p0, p1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->onCreate$Jh8KAlIX(Landroid/app/Activity;Landroid/os/Bundle;)V
    const/4 p1, 0x1
    :try_start_0
    invoke-static {p0, p1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->requestWindowFeature$7Fqr8wcd(Landroid/app/Activity;I)Z
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getWindow$tDzFIJaR(Landroid/app/Activity;)Landroid/view/Window;
    move-result-object v0
    const/16 v1, 0x400
    invoke-static {v0, v1, v1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setFlags$38Vj7X25(Landroid/view/Window;II)V
    sget v0, Lcom/amazon/aps/ads/R$layout;->mdtb_interstitial_ad:I
    invoke-static {p0, v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setContentView$Zr0LrAYu(Landroid/app/Activity;I)V
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getIntent$AgDieJf2(Landroid/app/Activity;)Landroid/content/Intent;
    move-result-object v0
    const/4 v1, 0x0
    if-eqz v0, :cond_0
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getIntent$BmGWYzH6(Landroid/app/Activity;)Landroid/content/Intent;
    move-result-object v0
    const-string v2, "INTERSTITIAL_CACHE_KEY"
    invoke-static {v0, v2, v1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getIntExtra$d1rhE1vE(Landroid/content/Intent;Ljava/lang/String;I)I
    move-result v0
    iput v0, p0, Lcom/amazon/device/ads/DTBInterstitialActivity;->dtbAdInterstitialID:I
    invoke-static {v0}, Lcom/amazon/device/ads/DTBAdInterstitial;->getFromCache(I)Lcom/amazon/device/ads/DTBAdInterstitial;
    move-result-object v0
    iput-object v0, p0, Lcom/amazon/device/ads/DTBInterstitialActivity;->interstitial:Lcom/amazon/device/ads/DTBAdInterstitial;
    goto :goto_0
    :catch_0
    move-exception p1
    goto/16 :goto_2
    :cond_0
    :goto_0
    iget-object v0, p0, Lcom/amazon/device/ads/DTBInterstitialActivity;->interstitial:Lcom/amazon/device/ads/DTBAdInterstitial;
    if-nez v0, :cond_1
    sget-object p1, Lcom/amazon/aps/shared/analytics/APSEventSeverity;->FATAL:Lcom/amazon/aps/shared/analytics/APSEventSeverity;
    sget-object v0, Lcom/amazon/aps/shared/analytics/APSEventType;->LOG:Lcom/amazon/aps/shared/analytics/APSEventType;
    const-string v1, "DTBInterstitialActivity is invoked with the cache data null"
    invoke-static {p1, v0, v1}, Lcom/amazon/aps/shared/APSAnalytics;->logEvent(Lcom/amazon/aps/shared/analytics/APSEventSeverity;Lcom/amazon/aps/shared/analytics/APSEventType;Ljava/lang/String;)V
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->finish$dCn6baUd(Landroid/app/Activity;)V
    return-void
    :cond_1
    sget v0, Lcom/amazon/aps/ads/R$id;->inter_container:I
    invoke-static {p0, v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->findViewById$7R2mEjpq(Landroid/app/Activity;I)Landroid/view/View;
    move-result-object v0
    check-cast v0, Landroid/widget/RelativeLayout;
    new-instance v2, Ljava/lang/ref/WeakReference;
    iget-object v3, p0, Lcom/amazon/device/ads/DTBInterstitialActivity;->interstitial:Lcom/amazon/device/ads/DTBAdInterstitial;
    invoke-static {v3}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$Vjm8Ypa9(Lcom/amazon/device/ads/DTBAdInterstitial;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v3
    invoke-direct {v2, v3}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    iput-object v2, p0, Lcom/amazon/device/ads/DTBInterstitialActivity;->adView:Ljava/lang/ref/WeakReference;
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$g3erYd5h(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v2
    invoke-static {v2, v1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setScrollEnabled$SVc11b17(Lcom/amazon/aps/ads/util/adview/ApsAdViewBase;Z)V
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$sNeQjLqu(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v2
    invoke-static {v2}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getParent$gS7L9BLU(Landroid/view/View;)Landroid/view/ViewParent;
    move-result-object v2
    if-eqz v2, :cond_2
    instance-of v3, v2, Landroid/view/ViewGroup;
    if-eqz v3, :cond_2
    check-cast v2, Landroid/view/ViewGroup;
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$unj4vX5G(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v3
    invoke-static {v2, v3}, Lcom/amazon/device/ads/DTBInterstitialActivity;->removeView$GNXqbq9n(Landroid/view/ViewGroup;Landroid/view/View;)V
    :cond_2
    sget v2, Lcom/amazon/aps/ads/R$id;->mraid_close_indicator:I
    invoke-static {p0, v2}, Lcom/amazon/device/ads/DTBInterstitialActivity;->findViewById$jJ70jYPQ(Landroid/app/Activity;I)Landroid/view/View;
    move-result-object v2
    check-cast v2, Landroid/widget/LinearLayout;
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$cYzJ62uG(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v3
    const/4 v4, -0x1
    invoke-static {v0, v3, v4, v4}, Lcom/amazon/device/ads/DTBInterstitialActivity;->addView$WjDRJiXH(Landroid/view/ViewGroup;Landroid/view/View;II)V
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$H0Nt81q5(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v0
    invoke-static {v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getController$w16i5CYM(Lcom/amazon/device/ads/DTBAdView;)Lcom/amazon/device/ads/DTBAdMRAIDController;
    move-result-object v0
    invoke-static {v0, p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setCustomButtonListener$PPcjBKFv(Lcom/amazon/device/ads/DTBAdMRAIDController;Lcom/amazon/device/ads/DTBMRAIDCloseButtonListener;)V
    invoke-static {v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getDtbOmSdkSessionManager$okzsp0VN(Lcom/amazon/device/ads/DTBAdMRAIDController;)Lcom/amazon/device/ads/DtbOmSdkSessionManager;
    move-result-object v3
    if-eqz v3, :cond_3
    invoke-static {v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getDtbOmSdkSessionManager$tjuELhmj(Lcom/amazon/device/ads/DTBAdMRAIDController;)Lcom/amazon/device/ads/DtbOmSdkSessionManager;
    move-result-object v0
    sget v3, Lcom/amazon/aps/ads/R$id;->mraid_close_indicator:I
    invoke-static {v2, v3}, Lcom/amazon/device/ads/DTBInterstitialActivity;->findViewById$QyAlAhFc(Landroid/view/View;I)Landroid/view/View;
    move-result-object v3
    sget-object v4, Lwd/h;->b:Lwd/h;
    invoke-static {v0, v3, v4}, Lcom/amazon/device/ads/DTBInterstitialActivity;->addFriendlyObstruction$benQtFoF(Lcom/amazon/device/ads/DtbOmSdkSessionManager;Landroid/view/View;Lwd/h;)V
    :cond_3
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getUseCustomClose$2QRvkB37(Lcom/amazon/device/ads/DTBInterstitialActivity;)Z
    move-result v0
    if-eqz v0, :cond_4
    const/4 v0, 0x4
    goto :goto_1
    :cond_4
    move v0, v1
    :goto_1
    invoke-static {v2, v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setVisibility$oXFuIxxT(Landroid/view/View;I)V
    invoke-static {v2}, Lcom/amazon/device/ads/DTBInterstitialActivity;->bringToFront$qO86MC6Q(Landroid/view/View;)V
    invoke-static {v2, v1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setBackgroundColor$Kn6kHOrN(Landroid/view/View;I)V
    invoke-static {v2, p1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setOrientation$yh4RBYV0(Landroid/widget/LinearLayout;I)V
    new-instance p1, Landroid/widget/ImageView;
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getAdView$Q4pfynSo(Lcom/amazon/device/ads/DTBInterstitialActivity;)Lcom/amazon/device/ads/DTBAdView;
    move-result-object v0
    invoke-static {v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->getContext$xrx0YQDw(Landroid/view/View;)Landroid/content/Context;
    move-result-object v0
    invoke-direct {p1, v0}, Landroid/widget/ImageView;-><init>(Landroid/content/Context;)V
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;
    const/16 v3, 0x18
    invoke-static {v3}, Lcom/amazon/device/ads/DTBAdUtil;->sizeToDevicePixels(I)I
    move-result v4
    invoke-static {v3}, Lcom/amazon/device/ads/DTBAdUtil;->sizeToDevicePixels(I)I
    move-result v3
    invoke-direct {v0, v4, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V
    const/16 v3, 0xe
    invoke-static {v3}, Lcom/amazon/device/ads/DTBAdUtil;->sizeToDevicePixels(I)I
    move-result v4
    invoke-static {v3}, Lcom/amazon/device/ads/DTBAdUtil;->sizeToDevicePixels(I)I
    move-result v3
    invoke-static {v0, v4, v3, v1, v1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setMargins$Bg8FwMza(Landroid/view/ViewGroup$MarginLayoutParams;IIII)V
    sget v1, Lcom/amazon/aps/ads/R$drawable;->mraid_close:I
    invoke-static {p0, v1}, Lk/a;->b(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;
    move-result-object v1
    invoke-static {p1, v1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setImageDrawable$vVRNz7WF(Landroid/widget/ImageView;Landroid/graphics/drawable/Drawable;)V
    invoke-static {v2, p1, v0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->addView$EXaUgEJv(Landroid/view/ViewGroup;Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    new-instance p1, Lcom/amazon/device/ads/DTBInterstitialActivity$1;
    invoke-direct {p1, p0}, Lcom/amazon/device/ads/DTBInterstitialActivity$1;-><init>(Lcom/amazon/device/ads/DTBInterstitialActivity;)V
    invoke-static {v2, p1}, Lcom/amazon/device/ads/DTBInterstitialActivity;->setOnTouchListener$CpkPpqrc(Landroid/view/View;Landroid/view/View$OnTouchListener;)V
    :try_end_0
    return-void
    :goto_2
    sget-object v0, Lcom/amazon/aps/shared/analytics/APSEventSeverity;->FATAL:Lcom/amazon/aps/shared/analytics/APSEventSeverity;
    sget-object v1, Lcom/amazon/aps/shared/analytics/APSEventType;->EXCEPTION:Lcom/amazon/aps/shared/analytics/APSEventType;
    const-string v2, "Fail to create DTBInterstitial Activity"
    invoke-static {v0, v1, v2, p1}, Lcom/amazon/aps/shared/APSAnalytics;->logEvent(Lcom/amazon/aps/shared/analytics/APSEventSeverity;Lcom/amazon/aps/shared/analytics/APSEventType;Ljava/lang/String;Ljava/lang/Exception;)V
    invoke-static {p0}, Lcom/amazon/device/ads/DTBInterstitialActivity;->finish$9GCkADwY(Landroid/app/Activity;)V
    return-void
