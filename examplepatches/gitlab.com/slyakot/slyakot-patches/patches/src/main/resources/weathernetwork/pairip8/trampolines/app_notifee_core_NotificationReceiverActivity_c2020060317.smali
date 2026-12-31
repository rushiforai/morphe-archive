    invoke-static {p0, p1}, Lapp/notifee/core/NotificationReceiverActivity;->onCreate$LGSjiwQP(Landroid/app/Activity;Landroid/os/Bundle;)V
    invoke-static {p0}, Lapp/notifee/core/NotificationReceiverActivity;->getIntent$LpMEU3tU(Landroid/app/Activity;)Landroid/content/Intent;
    move-result-object p1
    invoke-static {p0, p1}, Lzj/p;->a(Landroid/content/Context;Landroid/content/Intent;)V
    invoke-static {p0}, Lapp/notifee/core/NotificationReceiverActivity;->finish$svMW1Qn4(Landroid/app/Activity;)V
    return-void
