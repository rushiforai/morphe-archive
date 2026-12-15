.class public final Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;
.super Landroid/app/Activity;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private final a(Z)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lolo;->a(Landroid/content/Context;)Lolq;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1}, Lolq;->c(Z)V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method protected final onActivityResult(IILandroid/content/Intent;)V
    .locals 0

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    new-instance p3, Landroid/content/Intent;

    .line 4
    .line 5
    invoke-direct {p3}, Landroid/content/Intent;-><init>()V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-super {p0, p1, p2, p3}, Landroid/app/Activity;->onActivityResult(IILandroid/content/Intent;)V

    .line 9
    .line 10
    .line 11
    const p3, 0xbbdfc0

    .line 12
    .line 13
    .line 14
    if-ne p1, p3, :cond_2

    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->finish()V

    .line 17
    .line 18
    .line 19
    const/4 p1, -0x1

    .line 20
    if-ne p2, p1, :cond_1

    .line 21
    .line 22
    const/4 p1, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const/4 p1, 0x0

    .line 25
    :goto_0
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->a(Z)V

    .line 26
    .line 27
    .line 28
    :cond_2
    return-void
.end method

.method protected final onCreate(Landroid/os/Bundle;)V
    .locals 3

    .line 1
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-static {p1}, Lolo;->a(Landroid/content/Context;)Lolq;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {p1}, Lolq;->a()Lwim;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->finish()V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-static {p0}, Lwhw;->a(Landroid/content/Context;)Lwid;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const v1, 0xbbdfc0

    .line 27
    .line 28
    .line 29
    const/4 v2, 0x0

    .line 30
    :try_start_0
    invoke-interface {v0, p1, p0, v1}, Lwid;->g(Lwim;Landroid/app/Activity;I)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-nez p1, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->finish()V

    .line 37
    .line 38
    .line 39
    invoke-direct {p0, v2}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->a(Z)V
    :try_end_0
    .catch Landroid/content/IntentSender$SendIntentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :catch_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->finish()V

    .line 44
    .line 45
    .line 46
    invoke-direct {p0, v2}, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;->a(Z)V

    .line 47
    .line 48
    .line 49
    :cond_1
    :goto_0
    return-void
.end method
