# Muse 20 (20.0.0.10.143, versionCode 1062501698) adaptation of jsonhooks19.
# Unchanged body: onActivityResult is added new, refs resolve on 20.
.class public Lcom/facebook/aura/main/AuraMainActivity;
.super Landroidx/appcompat/app/AppCompatActivity;

.method public onActivityResult(IILandroid/content/Intent;)V
    .locals 0

    invoke-static {p0, p1, p2, p3}, Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugJsonBridge;->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)V

    invoke-super {p0, p1, p2, p3}, Landroidx/appcompat/app/AppCompatActivity;->onActivityResult(IILandroid/content/Intent;)V

    return-void
.end method
