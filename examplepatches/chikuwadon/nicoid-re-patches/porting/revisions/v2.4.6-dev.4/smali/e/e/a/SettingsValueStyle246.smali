.class public final Le/e/a/SettingsValueStyle246;
.super Ljava/lang/Object;
.source "SettingsValueStyle246.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Le/e/a/SettingsValueStyle246$Api28;,
        Le/e/a/SettingsValueStyle246$Choice;,
        Le/e/a/SettingsValueStyle246$Row;,
        Le/e/a/SettingsValueStyle246$Slider;,
        Le/e/a/SettingsValueStyle246$TextStyle;
    }
.end annotation


# static fields
.field private static final ACCENT:I = 0x7f03005e

.field private static final CHOICES:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Landroid/preference/Preference;",
            "Le/e/a/SettingsValueStyle246$Choice;",
            ">;"
        }
    .end annotation
.end field

.field private static final DEFAULTS:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Landroid/preference/Preference;",
            "Ljava/lang/Object;",
            ">;"
        }
    .end annotation
.end field

.field private static final DEFAULT_ATTR:[I

.field private static final ROWS:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Landroid/preference/Preference;",
            "Le/e/a/SettingsValueStyle246$Row;",
            ">;"
        }
    .end annotation
.end field

.field private static final SLIDERS:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Landroid/preference/Preference;",
            "Le/e/a/SettingsValueStyle246$Slider;",
            ">;"
        }
    .end annotation
.end field

.field private static final XML_DEFAULTS:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Landroid/content/Context;",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ">;>;"
        }
    .end annotation
.end field


# direct methods
.method static constructor <clinit>()V
    .registers 1

    .line 28
    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    sput-object v0, Le/e/a/SettingsValueStyle246;->DEFAULTS:Ljava/util/Map;

    .line 29
    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    sput-object v0, Le/e/a/SettingsValueStyle246;->SLIDERS:Ljava/util/Map;

    .line 30
    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    sput-object v0, Le/e/a/SettingsValueStyle246;->CHOICES:Ljava/util/Map;

    .line 31
    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    sput-object v0, Le/e/a/SettingsValueStyle246;->ROWS:Ljava/util/Map;

    .line 32
    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    sput-object v0, Le/e/a/SettingsValueStyle246;->XML_DEFAULTS:Ljava/util/Map;

    .line 33
    const v0, 0x10101ed

    filled-new-array {v0}, [I

    move-result-object v0

    sput-object v0, Le/e/a/SettingsValueStyle246;->DEFAULT_ATTR:[I

    .line 34
    return-void
.end method

.method private constructor <init>()V
    .registers 1

    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static synthetic access$0(Landroid/content/Context;ILandroid/view/View;I)I
    .registers 4

    .line 284
    invoke-static {p0, p1, p2, p3}, Le/e/a/SettingsValueStyle246;->color(Landroid/content/Context;ILandroid/view/View;I)I

    move-result p0

    return p0
.end method

.method static synthetic access$1(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V
    .registers 4

    .line 280
    invoke-static {p0, p1, p2, p3}, Le/e/a/SettingsValueStyle246;->span(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V

    return-void
.end method

.method public static bind(Landroid/preference/PreferenceActivity;)V
    .registers 6

    .line 231
    invoke-virtual {p0}, Landroid/preference/PreferenceActivity;->getListView()Landroid/widget/ListView;

    move-result-object p0

    .line 232
    if-eqz p0, :cond_45

    invoke-virtual {p0}, Landroid/widget/ListView;->getAdapter()Landroid/widget/ListAdapter;

    move-result-object v0

    if-eqz v0, :cond_45

    .line 233
    invoke-virtual {p0}, Landroid/widget/ListView;->getFirstVisiblePosition()I

    move-result v0

    .line 234
    const/4 v1, 0x0

    :goto_11
    invoke-virtual {p0}, Landroid/widget/ListView;->getChildCount()I

    move-result v2

    if-lt v1, v2, :cond_18

    .line 242
    return-void

    .line 235
    :cond_18
    add-int v2, v0, v1

    invoke-virtual {p0, v2}, Landroid/widget/ListView;->getItemAtPosition(I)Ljava/lang/Object;

    move-result-object v2

    .line 236
    instance-of v3, v2, Landroid/preference/Preference;

    if-nez v3, :cond_23

    goto :goto_42

    .line 237
    :cond_23
    sget-object v3, Le/e/a/SettingsValueStyle246;->ROWS:Ljava/util/Map;

    invoke-interface {v3, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Le/e/a/SettingsValueStyle246$Row;

    .line 238
    if-nez v2, :cond_2e

    goto :goto_42

    .line 239
    :cond_2e
    invoke-virtual {p0, v1}, Landroid/widget/ListView;->getChildAt(I)Landroid/view/View;

    move-result-object v3

    const v4, 0x1020010

    invoke-virtual {v3, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    .line 240
    instance-of v4, v3, Landroid/widget/TextView;

    if-eqz v4, :cond_42

    check-cast v3, Landroid/widget/TextView;

    invoke-virtual {v2, v3}, Le/e/a/SettingsValueStyle246$Row;->bind(Landroid/widget/TextView;)V

    .line 234
    :cond_42
    :goto_42
    add-int/lit8 v1, v1, 0x1

    goto :goto_11

    .line 232
    :cond_45
    return-void
.end method

.method static changed(Ljava/lang/Object;Ljava/lang/Object;)Z
    .registers 2

    .line 80
    if-eqz p0, :cond_c

    if-eqz p1, :cond_c

    invoke-virtual {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-nez p0, :cond_c

    const/4 p0, 0x1

    return p0

    :cond_c
    const/4 p0, 0x0

    return p0
.end method

.method public static choice(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;[II)V
    .registers 13

    .line 110
    sget-object v0, Le/e/a/SettingsValueStyle246;->CHOICES:Ljava/util/Map;

    new-instance v1, Le/e/a/SettingsValueStyle246$Choice;

    move-object v2, p1

    move-object v3, p2

    move-object v4, p3

    move-object v5, p4

    move v6, p5

    invoke-direct/range {v1 .. v6}, Le/e/a/SettingsValueStyle246$Choice;-><init>(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;[II)V

    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    return-void
.end method

.method private static color(Landroid/content/Context;ILandroid/view/View;I)I
    .registers 4

    .line 285
    filled-new-array {p1}, [I

    move-result-object p1

    invoke-virtual {p0, p1}, Landroid/content/Context;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    move-result-object p0

    .line 287
    const/4 p1, 0x0

    :try_start_9
    invoke-virtual {p0, p1}, Landroid/content/res/TypedArray;->getColorStateList(I)Landroid/content/res/ColorStateList;

    move-result-object p1

    .line 288
    if-eqz p1, :cond_1b

    invoke-virtual {p2}, Landroid/view/View;->getDrawableState()[I

    move-result-object p2

    .line 289
    invoke-virtual {p1}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    move-result p3

    .line 288
    invoke-virtual {p1, p2, p3}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    move-result p3
    :try_end_1b
    .catchall {:try_start_9 .. :try_end_1b} :catchall_1f

    .line 291
    :cond_1b
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->recycle()V

    .line 288
    return p3

    .line 290
    :catchall_1f
    move-exception p1

    .line 291
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->recycle()V

    .line 292
    throw p1
.end method

.method private static fullscreenFlag(Ljava/lang/String;)Ljava/lang/String;
    .registers 2

    .line 74
    const-string v0, "videolist_tap"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_b

    const-string p0, "nicoid_fullscreen_tap262"

    return-object p0

    .line 75
    :cond_b
    const-string v0, "intent_type"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_16

    const-string p0, "nicoid_fullscreen_link262"

    return-object p0

    .line 76
    :cond_16
    const/4 p0, 0x0

    return-object p0
.end method

.method public static hold(Landroid/preference/Preference;FLjava/lang/String;)V
    .registers 5

    .line 101
    const v0, 0xff1a

    invoke-virtual {p2, v0}, Ljava/lang/String;->indexOf(I)I

    move-result v0

    .line 102
    if-gez v0, :cond_f

    const-string v0, ": "

    invoke-virtual {p2, v0}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v0

    .line 103
    :cond_f
    if-gez v0, :cond_13

    move-object v1, p2

    goto :goto_18

    :cond_13
    const/4 v1, 0x0

    invoke-virtual {p2, v1, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v1

    .line 104
    :goto_18
    if-gez v0, :cond_1d

    const-string p2, ""

    goto :goto_27

    :cond_1d
    add-int/lit8 v0, v0, 0x1

    invoke-virtual {p2, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p2

    .line 105
    :goto_27
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object p1

    const/high16 v0, 0x40000000    # 2.0f

    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v0

    invoke-static {p1, v0}, Le/e/a/SettingsValueStyle246;->changed(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result p1

    invoke-static {p0, v1, p2, p1}, Le/e/a/SettingsValueStyle246;->update(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 106
    return-void
.end method

.method public static prepare(Landroid/preference/Preference;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;)V
    .registers 11
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/preference/Preference;",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "*>;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ")V"
        }
    .end annotation

    .line 144
    invoke-virtual {p0}, Landroid/preference/Preference;->getKey()Ljava/lang/String;

    move-result-object v0

    .line 145
    if-nez v0, :cond_7

    return-void

    .line 146
    :cond_7
    invoke-interface {p1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    .line 147
    sget-object v2, Le/e/a/SettingsValueStyle246;->DEFAULTS:Ljava/util/Map;

    invoke-interface {v2, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    .line 148
    sget-object v3, Le/e/a/SettingsValueStyle246;->CHOICES:Ljava/util/Map;

    invoke-interface {v3, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Le/e/a/SettingsValueStyle246$Choice;

    .line 149
    sget-object v4, Le/e/a/SettingsValueStyle246;->SLIDERS:Ljava/util/Map;

    invoke-interface {v4, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Le/e/a/SettingsValueStyle246$Slider;

    .line 150
    const/4 v5, 0x1

    const-string v6, ""

    if-eqz v4, :cond_6e

    .line 151
    invoke-virtual {p0}, Landroid/preference/Preference;->getContext()Landroid/content/Context;

    move-result-object p1

    .line 152
    iget p2, v4, Le/e/a/SettingsValueStyle246$Slider;->initial:I

    iget p3, v4, Le/e/a/SettingsValueStyle246$Slider;->minimum:I

    iget v1, v4, Le/e/a/SettingsValueStyle246$Slider;->maximum:I

    .line 151
    invoke-static {p1, v0, p2, p3, v1}, Le/e/a/CommentOptions;->value(Landroid/content/Context;Ljava/lang/String;III)I

    move-result p1

    .line 153
    iget p2, v4, Le/e/a/SettingsValueStyle246$Slider;->initial:I

    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 154
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    .line 155
    iget-object p2, v4, Le/e/a/SettingsValueStyle246$Slider;->suffix:Ljava/lang/String;

    invoke-static {p1, p2}, Le/e/a/CommentOptions;->label(ILjava/lang/String;)Ljava/lang/String;

    move-result-object p3

    .line 156
    invoke-virtual {p0}, Landroid/preference/Preference;->getSummary()Ljava/lang/CharSequence;

    move-result-object p1

    .line 157
    if-nez p1, :cond_4b

    move-object p1, v6

    .line 158
    :cond_4b
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    .line 159
    const p2, 0xff1a

    invoke-virtual {p1, p2}, Ljava/lang/String;->indexOf(I)I

    move-result p2

    .line 160
    if-gez p2, :cond_5e

    const-string p2, ": "

    invoke-virtual {p1, p2}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result p2

    .line 161
    :cond_5e
    if-gez p2, :cond_62

    move-object p2, v6

    goto :goto_6c

    :cond_62
    add-int/2addr p2, v5

    invoke-virtual {p1, p2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p1

    move-object p2, p1

    .line 162
    :goto_6c
    goto/16 :goto_1c3

    :cond_6e
    const/4 v4, 0x0

    if-eqz v3, :cond_a5

    .line 163
    iget-object p2, v3, Le/e/a/SettingsValueStyle246$Choice;->key:Ljava/lang/String;

    invoke-interface {p1, p2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    .line 164
    instance-of p2, p1, Ljava/lang/Integer;

    if-eqz p2, :cond_82

    check-cast p1, Ljava/lang/Integer;

    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result v5

    goto :goto_92

    .line 165
    :cond_82
    instance-of p2, p1, Ljava/lang/Boolean;

    if-eqz p2, :cond_90

    check-cast p1, Ljava/lang/Boolean;

    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p1

    if-nez p1, :cond_92

    const/4 v5, 0x0

    goto :goto_92

    :cond_90
    iget v5, v3, Le/e/a/SettingsValueStyle246$Choice;->initial:I

    .line 164
    :cond_92
    :goto_92
    nop

    .line 166
    iget p1, v3, Le/e/a/SettingsValueStyle246$Choice;->initial:I

    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 167
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    .line 168
    invoke-virtual {v3, v5}, Le/e/a/SettingsValueStyle246$Choice;->label(I)Ljava/lang/String;

    move-result-object p3

    .line 169
    iget-object p2, v3, Le/e/a/SettingsValueStyle246$Choice;->description:Ljava/lang/String;

    .line 170
    goto/16 :goto_1c3

    :cond_a5
    instance-of v3, p0, Landroid/preference/ListPreference;

    if-eqz v3, :cond_12c

    .line 171
    move-object v3, p0

    check-cast v3, Landroid/preference/ListPreference;

    .line 172
    if-nez v2, :cond_ba

    invoke-virtual {v3}, Landroid/preference/ListPreference;->getContext()Landroid/content/Context;

    move-result-object v2

    invoke-static {v2}, Le/e/a/SettingsValueStyle246;->xmlDefaults(Landroid/content/Context;)Ljava/util/Map;

    move-result-object v2

    invoke-interface {v2, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    .line 173
    :cond_ba
    if-nez v1, :cond_c6

    invoke-virtual {v3}, Landroid/preference/ListPreference;->isPersistent()Z

    move-result v4

    if-nez v4, :cond_c6

    invoke-virtual {v3}, Landroid/preference/ListPreference;->getValue()Ljava/lang/String;

    move-result-object v1

    .line 174
    :cond_c6
    if-nez v1, :cond_d0

    if-nez v2, :cond_cf

    invoke-virtual {v3}, Landroid/preference/ListPreference;->getValue()Ljava/lang/String;

    move-result-object v1

    goto :goto_d0

    :cond_cf
    move-object v1, v2

    .line 175
    :cond_d0
    :goto_d0
    invoke-static {v0}, Le/e/a/SettingsValueStyle246;->fullscreenFlag(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 176
    if-eqz v0, :cond_e5

    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-interface {p1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    invoke-virtual {v4, p1}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_e5

    const-string p1, "nicoid_fullscreen262"

    move-object v1, p1

    .line 177
    :cond_e5
    invoke-virtual {v3}, Landroid/preference/ListPreference;->getEntries()[Ljava/lang/CharSequence;

    move-result-object p1

    .line 178
    instance-of v0, v1, Ljava/lang/String;

    if-eqz v0, :cond_f5

    move-object v0, v1

    check-cast v0, Ljava/lang/String;

    invoke-virtual {v3, v0}, Landroid/preference/ListPreference;->findIndexOfValue(Ljava/lang/String;)I

    move-result v0

    goto :goto_f6

    :cond_f5
    const/4 v0, -0x1

    .line 179
    :goto_f6
    if-eqz p1, :cond_107

    if-ltz v0, :cond_107

    array-length v4, p1

    if-ge v0, v4, :cond_107

    aget-object v4, p1, v0

    if-eqz v4, :cond_107

    .line 180
    aget-object p1, p1, v0

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p3

    .line 182
    :cond_107
    if-nez p2, :cond_1c3

    .line 183
    invoke-virtual {v3}, Landroid/preference/ListPreference;->getSummary()Ljava/lang/CharSequence;

    move-result-object p1

    .line 184
    if-nez p1, :cond_111

    move-object p1, v6

    goto :goto_115

    :cond_111
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    .line 185
    :goto_115
    invoke-virtual {v3}, Landroid/preference/ListPreference;->getEntry()Ljava/lang/CharSequence;

    move-result-object p2

    .line 186
    if-eqz p2, :cond_123

    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p1, p2}, Le/e/a/SettingsValueStyle246;->withoutValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    :cond_123
    move-object p2, p1

    .line 187
    if-eqz p3, :cond_1c3

    invoke-static {p2, p3}, Le/e/a/SettingsValueStyle246;->withoutValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    .line 189
    goto/16 :goto_1c3

    :cond_12c
    const-string v3, "default_playback_speed"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_16e

    .line 190
    const/16 p1, 0x14

    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 192
    :try_start_13a
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    move-result p1

    .line 193
    invoke-static {p1}, Ljava/lang/Float;->isNaN(F)Z

    move-result v0

    if-nez v0, :cond_167

    invoke-static {p1}, Ljava/lang/Float;->isInfinite(F)Z

    move-result v0

    if-nez v0, :cond_167

    .line 194
    const/high16 v0, 0x41a00000    # 20.0f

    mul-float p1, p1, v0

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p1

    const/16 v0, 0x3c

    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    move-result p1

    const/4 v0, 0x2

    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    move-result p1

    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1
    :try_end_165
    .catch Ljava/lang/NumberFormatException; {:try_start_13a .. :try_end_165} :catch_16a

    move-object v1, p1

    goto :goto_168

    .line 193
    :cond_167
    move-object v1, v2

    :goto_168
    nop

    .line 195
    goto :goto_1c3

    :catch_16a
    move-exception p1

    .line 196
    nop

    .line 198
    move-object v1, v2

    goto :goto_1c3

    :cond_16e
    const-string v3, "hold_playback_speed"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_177

    .line 199
    return-void

    .line 200
    :cond_177
    const-string v3, "app_theme"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_1a8

    .line 201
    nop

    .line 202
    instance-of p2, v1, Ljava/lang/String;

    if-eqz p2, :cond_187

    check-cast v1, Ljava/lang/String;

    goto :goto_188

    :cond_187
    const/4 v1, 0x0

    .line 203
    :goto_188
    sget-object p2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    const-string p3, "material_you_mode"

    invoke-interface {p1, p3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    move-result p1

    .line 202
    invoke-static {v1, p1}, Le/e/a/ThemeRules;->mode(Ljava/lang/String;Z)Ljava/lang/String;

    move-result-object v1

    .line 204
    invoke-virtual {p0}, Landroid/preference/Preference;->getContext()Landroid/content/Context;

    move-result-object p1

    move-object p2, v1

    check-cast p2, Ljava/lang/String;

    invoke-static {p1, v1}, Le/e/a/ThemeChoice;->displayName(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p3

    .line 205
    nop

    .line 206
    const-string v2, "light"

    move-object p2, v6

    goto :goto_1c3

    :cond_1a8
    const-string p1, "local_watch_history_limit"

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_1b5

    .line 207
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    goto :goto_1c2

    .line 208
    :cond_1b5
    const-string p1, "show_watch_progress"

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_1c2

    .line 209
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    goto :goto_1c3

    .line 208
    :cond_1c2
    :goto_1c2
    nop

    .line 211
    :cond_1c3
    :goto_1c3
    if-eqz p3, :cond_1d6

    invoke-virtual {p3}, Ljava/lang/String;->isEmpty()Z

    move-result p1

    if-nez p1, :cond_1d6

    .line 218
    if-eqz p2, :cond_1ce

    move-object v6, p2

    .line 219
    :cond_1ce
    invoke-static {v1, v2}, Le/e/a/SettingsValueStyle246;->changed(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result p1

    invoke-static {p0, p3, v6, p1}, Le/e/a/SettingsValueStyle246;->update(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 220
    return-void

    .line 212
    :cond_1d6
    sget-object p1, Le/e/a/SettingsValueStyle246;->ROWS:Ljava/util/Map;

    invoke-interface {p1, p0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 213
    invoke-virtual {p0}, Landroid/preference/Preference;->getSummary()Ljava/lang/CharSequence;

    move-result-object p1

    .line 214
    if-eqz p2, :cond_1f3

    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    move-result p3

    if-nez p3, :cond_1f3

    if-eqz p1, :cond_1ea

    move-object v6, p1

    :cond_1ea
    invoke-virtual {p2, v6}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    move-result p1

    if-nez p1, :cond_1f3

    .line 215
    invoke-virtual {p0, p2}, Landroid/preference/Preference;->setSummary(Ljava/lang/CharSequence;)V

    .line 216
    :cond_1f3
    return-void
.end method

.method public static setDefault(Landroid/preference/Preference;Ljava/lang/Object;)V
    .registers 3

    .line 39
    invoke-virtual {p0, p1}, Landroid/preference/Preference;->setDefaultValue(Ljava/lang/Object;)V

    .line 40
    sget-object v0, Le/e/a/SettingsValueStyle246;->DEFAULTS:Ljava/util/Map;

    invoke-interface {v0, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    return-void
.end method

.method public static slider(Landroid/preference/Preference;IIILjava/lang/String;)V
    .registers 7

    .line 85
    sget-object v0, Le/e/a/SettingsValueStyle246;->SLIDERS:Ljava/util/Map;

    new-instance v1, Le/e/a/SettingsValueStyle246$Slider;

    invoke-direct {v1, p1, p2, p3, p4}, Le/e/a/SettingsValueStyle246$Slider;-><init>(IIILjava/lang/String;)V

    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    return-void
.end method

.method private static span(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V
    .registers 5

    .line 281
    const/16 v0, 0x21

    invoke-virtual {p0, p1, p2, p3, v0}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    .line 282
    return-void
.end method

.method private static update(Landroid/preference/Preference;Ljava/lang/String;Ljava/lang/String;Z)V
    .registers 6

    .line 223
    sget-object v0, Le/e/a/SettingsValueStyle246;->ROWS:Ljava/util/Map;

    invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Le/e/a/SettingsValueStyle246$Row;

    .line 224
    if-eqz v0, :cond_1e

    iget-boolean v1, v0, Le/e/a/SettingsValueStyle246$Row;->modified:Z

    if-ne v1, p3, :cond_1e

    iget-object v1, v0, Le/e/a/SettingsValueStyle246$Row;->label:Ljava/lang/String;

    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_1e

    .line 225
    iget-object v0, v0, Le/e/a/SettingsValueStyle246$Row;->description:Ljava/lang/String;

    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_28

    .line 226
    :cond_1e
    sget-object v0, Le/e/a/SettingsValueStyle246;->ROWS:Ljava/util/Map;

    new-instance v1, Le/e/a/SettingsValueStyle246$Row;

    invoke-direct {v1, p1, p2, p3}, Le/e/a/SettingsValueStyle246$Row;-><init>(Ljava/lang/String;Ljava/lang/String;Z)V

    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 228
    :cond_28
    return-void
.end method

.method private static withoutValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .registers 4

    .line 135
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_9

    const-string p0, ""

    return-object p0

    .line 136
    :cond_9
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v1, "\uff1a"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_3c

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v1, ":"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_3c

    .line 139
    return-object p0

    .line 137
    :cond_3c
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result p1

    add-int/lit8 p1, p1, 0x1

    invoke-virtual {p0, p1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private static xmlDefaults(Landroid/content/Context;)Ljava/util/Map;
    .registers 7
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/content/Context;",
            ")",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 44
    sget-object v0, Le/e/a/SettingsValueStyle246;->XML_DEFAULTS:Ljava/util/Map;

    invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/Map;

    .line 45
    if-eqz v0, :cond_b

    return-object v0

    .line 46
    :cond_b
    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 47
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    const-string v2, "xml"

    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v3

    const-string v4, "pref"

    invoke-virtual {v1, v4, v2, v3}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I

    move-result v1

    .line 48
    if-eqz v1, :cond_7c

    .line 49
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v2

    invoke-virtual {v2, v1}, Landroid/content/res/Resources;->getXml(I)Landroid/content/res/XmlResourceParser;

    move-result-object v1

    .line 51
    nop

    :goto_2b
    :try_start_2b
    invoke-interface {v1}, Landroid/content/res/XmlResourceParser;->next()I

    move-result v2
    :try_end_2f
    .catch Ljava/io/IOException; {:try_start_2b .. :try_end_2f} :catch_6e
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_2b .. :try_end_2f} :catch_6c
    .catchall {:try_start_2b .. :try_end_2f} :catchall_77

    const/4 v3, 0x1

    if-ne v2, v3, :cond_37

    .line 63
    nop

    .line 66
    invoke-interface {v1}, Landroid/content/res/XmlResourceParser;->close()V

    goto :goto_7c

    .line 52
    :cond_37
    :try_start_37
    invoke-interface {v1}, Landroid/content/res/XmlResourceParser;->getEventType()I

    move-result v2

    const/4 v3, 0x2

    if-eq v2, v3, :cond_3f

    goto :goto_2b

    .line 53
    :cond_3f
    invoke-static {v1}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    move-result-object v2

    .line 54
    const-string v3, "http://schemas.android.com/apk/res/android"

    const-string v4, "key"

    invoke-interface {v2, v3, v4}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    .line 55
    if-nez v3, :cond_4e

    goto :goto_2b

    .line 56
    :cond_4e
    sget-object v4, Le/e/a/SettingsValueStyle246;->DEFAULT_ATTR:[I

    invoke-virtual {p0, v2, v4}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    move-result-object v2
    :try_end_54
    .catch Ljava/io/IOException; {:try_start_37 .. :try_end_54} :catch_6e
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_37 .. :try_end_54} :catch_6c
    .catchall {:try_start_37 .. :try_end_54} :catchall_77

    .line 58
    const/4 v4, 0x0

    :try_start_55
    invoke-virtual {v2, v4}, Landroid/content/res/TypedArray;->hasValue(I)Z

    move-result v5

    if-eqz v5, :cond_63

    invoke-virtual {v2, v4}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v4

    invoke-interface {v0, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_62
    .catchall {:try_start_55 .. :try_end_62} :catchall_67

    .line 59
    nop

    .line 60
    :cond_63
    :try_start_63
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->recycle()V

    goto :goto_2b

    .line 59
    :catchall_67
    move-exception p0

    .line 60
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->recycle()V

    .line 61
    throw p0
    :try_end_6c
    .catch Ljava/io/IOException; {:try_start_63 .. :try_end_6c} :catch_6e
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_63 .. :try_end_6c} :catch_6c
    .catchall {:try_start_63 .. :try_end_6c} :catchall_77

    .line 63
    :catch_6c
    move-exception p0

    goto :goto_6f

    :catch_6e
    move-exception p0

    .line 64
    :goto_6f
    :try_start_6f
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v2, "Cannot read bundled preference defaults"

    invoke-direct {v0, v2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw v0
    :try_end_77
    .catchall {:try_start_6f .. :try_end_77} :catchall_77

    .line 65
    :catchall_77
    move-exception p0

    .line 66
    invoke-interface {v1}, Landroid/content/res/XmlResourceParser;->close()V

    .line 67
    throw p0

    .line 69
    :cond_7c
    :goto_7c
    sget-object v1, Le/e/a/SettingsValueStyle246;->XML_DEFAULTS:Ljava/util/Map;

    invoke-interface {v1, p0, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    return-object v0
.end method
