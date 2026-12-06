# Muse 18 (18.0.0.14.161, versionCode 1062301956) adaptation of the 1.2.2 jsonhooks activity hook.
# Stock 18 AuraMainActivity declares NO onActivityResult (verified) and its direct superclass is
# Landroidx/appcompat/app/AppCompatActivity (1.2.2 used FragmentActivity). The invoke-super MUST name
# the direct superclass, so this differs from 1.2.2. Bridge first, then super; same arg order.
# Added as a NEW method by replaceBodies (no host method to replace).
.class public Lcom/facebook/aura/main/AuraMainActivity;
.super Landroidx/appcompat/app/AppCompatActivity;

.method public onActivityResult(IILandroid/content/Intent;)V
    .locals 0

    invoke-static {p0, p1, p2, p3}, Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugJsonBridge;->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)V

    invoke-super {p0, p1, p2, p3}, Landroidx/appcompat/app/AppCompatActivity;->onActivityResult(IILandroid/content/Intent;)V

    return-void
.end method
