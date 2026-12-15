.class public abstract Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;
.super Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;
.source "PG"


# instance fields
.field private final ak:Lfdz;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lfdz;

    .line 5
    .line 6
    invoke-direct {v0}, Lfdz;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;->ak:Lfdz;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final Z()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;->ak:Lfdz;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    iput-boolean v1, v0, Lfdz;->j:Z

    .line 5
    .line 6
    iget-object v0, v0, Lfdz;->b:Lndy;

    .line 7
    .line 8
    invoke-virtual {v0}, Lndy;->h()V

    .line 9
    .line 10
    .line 11
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->Z()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public ab()V
    .locals 2

    .line 1
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->ab()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->ay:Lrfs;

    .line 5
    .line 6
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;->ak:Lfdz;

    .line 7
    .line 8
    const v1, 0x7f140cb1

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Lfdz;->e:Landroidx/preference/Preference;

    .line 16
    .line 17
    iget-object v0, p0, Lfdz;->e:Landroidx/preference/Preference;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    iget-object v0, p0, Lfdz;->h:Ljava/lang/CharSequence;

    .line 22
    .line 23
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget-object v0, p0, Lfdz;->e:Landroidx/preference/Preference;

    .line 30
    .line 31
    invoke-virtual {v0}, Landroidx/preference/Preference;->m()Ljava/lang/CharSequence;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iput-object v0, p0, Lfdz;->h:Ljava/lang/CharSequence;

    .line 36
    .line 37
    :cond_0
    iget-object v0, p0, Lfdz;->e:Landroidx/preference/Preference;

    .line 38
    .line 39
    iput-object p0, v0, Landroidx/preference/Preference;->o:Lcgj;

    .line 40
    .line 41
    :cond_1
    invoke-virtual {p0}, Lfdz;->d()V

    .line 42
    .line 43
    .line 44
    return-void
.end method

.method public final e(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->e(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;->ak:Lfdz;

    .line 5
    .line 6
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    iput-object p0, v0, Lfdz;->c:Landroid/content/Context;

    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    iput-boolean p0, v0, Lfdz;->j:Z

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    const-string p0, "CAPTCHA_NUMBER"

    .line 18
    .line 19
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-static {}, Lfdz;->a()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    :goto_0
    iput p0, v0, Lfdz;->d:I

    .line 29
    .line 30
    iget-object p0, v0, Lfdz;->b:Lndy;

    .line 31
    .line 32
    invoke-virtual {p0}, Lndy;->g()V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final h(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->h(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;->ak:Lfdz;

    .line 5
    .line 6
    const-string v0, "CAPTCHA_NUMBER"

    .line 7
    .line 8
    iget p0, p0, Lfdz;->d:I

    .line 9
    .line 10
    invoke-virtual {p1, v0, p0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
