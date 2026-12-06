# Muse 19 (19.0.0.18.147, versionCode 1062401822) adaptation of jsonhooks18.
.class public Lcom/facebook/aura/main/AuraMainActivity;
.super Landroidx/appcompat/app/AppCompatActivity;

.method public onActivityResult(IILandroid/content/Intent;)V
    .locals 0

    invoke-static {p0, p1, p2, p3}, Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugJsonBridge;->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)V

    invoke-super {p0, p1, p2, p3}, Landroidx/appcompat/app/AppCompatActivity;->onActivityResult(IILandroid/content/Intent;)V

    return-void
.end method
