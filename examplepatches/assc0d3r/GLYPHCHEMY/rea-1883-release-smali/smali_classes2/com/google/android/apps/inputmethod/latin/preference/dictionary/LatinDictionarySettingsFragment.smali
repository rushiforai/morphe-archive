.class public final Lcom/google/android/apps/inputmethod/latin/preference/dictionary/LatinDictionarySettingsFragment;
.super Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected final aD()I
    .locals 0

    .line 1
    const p0, 0x7f170edc

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final fC()V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lttq;->c(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    const v1, 0x7f140c31

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aY(I)Landroidx/preference/Preference;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    iget-object v2, v1, Landroidx/preference/Preference;->j:Landroid/content/Context;

    .line 19
    .line 20
    new-instance v3, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/CrossProfileDictionaryPreference;

    .line 21
    .line 22
    invoke-direct {v3, v2}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/CrossProfileDictionaryPreference;-><init>(Landroid/content/Context;)V

    .line 23
    .line 24
    .line 25
    const/4 v2, 0x0

    .line 26
    invoke-virtual {v3, v2}, Landroidx/preference/Preference;->O(Z)V

    .line 27
    .line 28
    .line 29
    invoke-static {v0}, Lttq;->f(Landroid/content/Context;)Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    const v2, 0x7f140cc7

    .line 34
    .line 35
    .line 36
    const v4, 0x7f140cc8

    .line 37
    .line 38
    .line 39
    const v5, 0x7f140c32

    .line 40
    .line 41
    .line 42
    const v6, 0x7f140c33

    .line 43
    .line 44
    .line 45
    if-eqz v0, :cond_0

    .line 46
    .line 47
    invoke-virtual {v3, v6}, Landroidx/preference/Preference;->U(I)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v3, v5}, Landroidx/preference/Preference;->S(I)V

    .line 51
    .line 52
    .line 53
    iget v0, v1, Landroidx/preference/Preference;->p:I

    .line 54
    .line 55
    invoke-virtual {v3, v0}, Landroidx/preference/Preference;->Q(I)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v1, v4}, Landroidx/preference/Preference;->U(I)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1, v2}, Landroidx/preference/Preference;->S(I)V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_0
    invoke-virtual {v1, v6}, Landroidx/preference/Preference;->U(I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->S(I)V

    .line 69
    .line 70
    .line 71
    iget v0, v1, Landroidx/preference/Preference;->p:I

    .line 72
    .line 73
    add-int/lit8 v0, v0, 0x1

    .line 74
    .line 75
    invoke-virtual {v3, v0}, Landroidx/preference/Preference;->Q(I)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->U(I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v3, v2}, Landroidx/preference/Preference;->S(I)V

    .line 82
    .line 83
    .line 84
    :goto_0
    invoke-virtual {p0}, Lcgs;->n()Landroidx/preference/PreferenceScreen;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-virtual {p0, v3}, Landroidx/preference/PreferenceGroup;->an(Landroidx/preference/Preference;)V

    .line 89
    .line 90
    .line 91
    :cond_1
    return-void
.end method
