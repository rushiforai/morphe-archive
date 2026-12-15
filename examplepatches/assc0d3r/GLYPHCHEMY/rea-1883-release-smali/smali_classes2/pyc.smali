.class public final Lpyc;
.super Landroid/widget/BaseAdapter;
.source "PG"


# static fields
.field private static final c:Lxhg;


# instance fields
.field public final a:Ljava/util/List;

.field public final b:Lqpl;

.field private final d:Landroid/content/Context;

.field private final e:I

.field private f:Lpho;

.field private final g:Ljava/util/List;

.field private h:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/languageselection/picker/LanguagePickerEntryAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpyc;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;ILjava/util/List;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Landroid/widget/BaseAdapter;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lpyc;->a:Ljava/util/List;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lpyc;->h:Z

    .line 13
    .line 14
    new-instance v0, Lhod;

    .line 15
    .line 16
    const/4 v1, 0x7

    .line 17
    invoke-direct {v0, p0, v1}, Lhod;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lpyc;->b:Lqpl;

    .line 21
    .line 22
    iput-object p1, p0, Lpyc;->d:Landroid/content/Context;

    .line 23
    .line 24
    iput p2, p0, Lpyc;->e:I

    .line 25
    .line 26
    iput-object p3, p0, Lpyc;->g:Ljava/util/List;

    .line 27
    .line 28
    return-void
.end method

.method private static b(Landroid/view/inputmethod/InputMethodInfo;Ljava/lang/String;Lskw;Landroid/content/res/Resources;Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p3, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/view/inputmethod/InputMethodInfo;->getServiceInfo()Landroid/content/pm/ServiceInfo;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    iget v1, v1, Landroid/content/pm/ServiceInfo;->labelRes:I

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    :try_start_0
    invoke-virtual {p0}, Landroid/view/inputmethod/InputMethodInfo;->getServiceInfo()Landroid/content/pm/ServiceInfo;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    iget v1, v1, Landroid/content/pm/ServiceInfo;->labelRes:I

    .line 17
    .line 18
    invoke-virtual {p3, v1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 22
    goto :goto_0

    .line 23
    :catch_0
    move-exception p3

    .line 24
    sget-object v1, Lpyc;->c:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Lxhd;

    .line 31
    .line 32
    invoke-interface {v1, p3}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p3

    .line 36
    check-cast p3, Lxhd;

    .line 37
    .line 38
    const/16 v1, 0x152

    .line 39
    .line 40
    const-string v2, "LanguagePickerEntryAdapter.java"

    .line 41
    .line 42
    const-string v3, "com/google/android/libraries/inputmethod/languageselection/picker/LanguagePickerEntryAdapter"

    .line 43
    .line 44
    const-string v4, "resolveImeLabel"

    .line 45
    .line 46
    invoke-interface {p3, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p3

    .line 50
    check-cast p3, Lxhd;

    .line 51
    .line 52
    const-string v1, "Failed to get ime label for subtype: %s/%s"

    .line 53
    .line 54
    invoke-interface {p3, v1, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    :cond_0
    :goto_0
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-eqz p1, :cond_1

    .line 62
    .line 63
    invoke-virtual {p0, p4}, Landroid/view/inputmethod/InputMethodInfo;->loadLabel(Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    :cond_1
    return-object v0
.end method

.method private final c(Landroid/view/inputmethod/InputMethodSubtype;Ljava/lang/String;Lskw;Landroid/content/res/Resources;Landroid/content/pm/ApplicationInfo;)Ljava/lang/CharSequence;
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_2

    .line 3
    .line 4
    if-eqz p4, :cond_0

    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->getNameResId()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    :try_start_0
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->getNameResId()I

    .line 13
    .line 14
    .line 15
    move-result p5

    .line 16
    invoke-virtual {p4, p5}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v0
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    goto :goto_0

    .line 21
    :catch_0
    move-exception p4

    .line 22
    sget-object p5, Lpyc;->c:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p5}, Lxgw;->c()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p5

    .line 28
    check-cast p5, Lxhd;

    .line 29
    .line 30
    invoke-interface {p5, p4}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p4

    .line 34
    check-cast p4, Lxhd;

    .line 35
    .line 36
    const/16 p5, 0x137

    .line 37
    .line 38
    const-string v1, "LanguagePickerEntryAdapter.java"

    .line 39
    .line 40
    const-string v2, "com/google/android/libraries/inputmethod/languageselection/picker/LanguagePickerEntryAdapter"

    .line 41
    .line 42
    const-string v3, "resolveSubtypeDisplayName"

    .line 43
    .line 44
    invoke-interface {p4, v2, v3, p5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p4

    .line 48
    check-cast p4, Lxhd;

    .line 49
    .line 50
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->getNameResId()I

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    const-string p5, "Failed to get subtype name for %s/%s, resId: %s"

    .line 59
    .line 60
    invoke-interface {p4, p5, p2, p3, p1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    if-eqz p5, :cond_1

    .line 65
    .line 66
    iget-object p4, p0, Lpyc;->d:Landroid/content/Context;

    .line 67
    .line 68
    invoke-virtual {p1, p4, p2, p5}, Landroid/view/inputmethod/InputMethodSubtype;->getDisplayName(Landroid/content/Context;Ljava/lang/String;Landroid/content/pm/ApplicationInfo;)Ljava/lang/CharSequence;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    :cond_1
    :goto_0
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    if-nez p1, :cond_2

    .line 77
    .line 78
    const-string p1, "%s"

    .line 79
    .line 80
    invoke-virtual {p1, v0}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 81
    .line 82
    .line 83
    move-result p1

    .line 84
    if-eqz p1, :cond_2

    .line 85
    .line 86
    if-eqz p3, :cond_2

    .line 87
    .line 88
    iget-object p0, p0, Lpyc;->d:Landroid/content/Context;

    .line 89
    .line 90
    invoke-virtual {p3, p0}, Lskw;->m(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    :cond_2
    return-object v0
.end method


# virtual methods
.method public final a()V
    .locals 12

    .line 1
    iget-object v0, p0, Lpyc;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lphn;->a()Lwyx;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-static {}, Lpyi;->b()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, 0x0

    .line 15
    if-eqz v2, :cond_5

    .line 16
    .line 17
    iget-object v2, p0, Lpyc;->d:Landroid/content/Context;

    .line 18
    .line 19
    invoke-virtual {v2}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    new-instance v5, Ljava/util/LinkedHashMap;

    .line 24
    .line 25
    invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

    .line 26
    .line 27
    .line 28
    iget-object v6, p0, Lpyc;->g:Ljava/util/List;

    .line 29
    .line 30
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 31
    .line 32
    .line 33
    move-result-object v7

    .line 34
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v8

    .line 38
    const/4 v9, 0x6

    .line 39
    if-eqz v8, :cond_0

    .line 40
    .line 41
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v8

    .line 45
    check-cast v8, Lskq;

    .line 46
    .line 47
    iget-object v10, v8, Lskq;->a:Landroid/view/inputmethod/InputMethodInfo;

    .line 48
    .line 49
    invoke-virtual {v10, v4}, Landroid/view/inputmethod/InputMethodInfo;->loadLabel(Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;

    .line 50
    .line 51
    .line 52
    move-result-object v10

    .line 53
    invoke-interface {v10}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v10

    .line 57
    new-instance v11, Lovl;

    .line 58
    .line 59
    invoke-direct {v11, v9}, Lovl;-><init>(I)V

    .line 60
    .line 61
    .line 62
    invoke-static {v5, v10, v11}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v9

    .line 66
    check-cast v9, Ljava/util/List;

    .line 67
    .line 68
    invoke-interface {v9, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_0
    invoke-interface {v5}, Ljava/util/Map;->isEmpty()Z

    .line 73
    .line 74
    .line 75
    move-result v7

    .line 76
    if-nez v7, :cond_2

    .line 77
    .line 78
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 79
    .line 80
    .line 81
    move-result v7

    .line 82
    const/4 v8, 0x1

    .line 83
    if-eqz v7, :cond_1

    .line 84
    .line 85
    invoke-interface {v5}, Ljava/util/Map;->size()I

    .line 86
    .line 87
    .line 88
    move-result v7

    .line 89
    if-le v7, v8, :cond_2

    .line 90
    .line 91
    :cond_1
    move v3, v8

    .line 92
    :cond_2
    iput-boolean v3, p0, Lpyc;->h:Z

    .line 93
    .line 94
    if-nez v3, :cond_3

    .line 95
    .line 96
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 97
    .line 98
    .line 99
    invoke-interface {v0, v6}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 100
    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_3
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    if-nez v3, :cond_4

    .line 108
    .line 109
    new-instance v3, Lpyb;

    .line 110
    .line 111
    invoke-virtual {v2}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    invoke-virtual {v2, v4}, Landroid/content/pm/ApplicationInfo;->loadLabel(Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    invoke-direct {v3, v2}, Lpyb;-><init>(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 130
    .line 131
    .line 132
    :cond_4
    new-instance v0, Ljub;

    .line 133
    .line 134
    invoke-direct {v0, p0, v9}, Ljub;-><init>(Ljava/lang/Object;I)V

    .line 135
    .line 136
    .line 137
    invoke-static {v5, v0}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 138
    .line 139
    .line 140
    goto :goto_1

    .line 141
    :cond_5
    iput-boolean v3, p0, Lpyc;->h:Z

    .line 142
    .line 143
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 144
    .line 145
    .line 146
    iget-object v1, p0, Lpyc;->g:Ljava/util/List;

    .line 147
    .line 148
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 149
    .line 150
    .line 151
    :goto_1
    invoke-static {}, Laakf;->l()Lpho;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    iput-object v0, p0, Lpyc;->f:Lpho;

    .line 156
    .line 157
    invoke-virtual {p0}, Lpyc;->notifyDataSetChanged()V

    .line 158
    .line 159
    .line 160
    return-void
.end method

.method public final areAllItemsEnabled()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lpyc;->h:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final getCount()I
    .locals 0

    .line 1
    iget-object p0, p0, Lpyc;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final getItem(I)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lpyc;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getItemId(I)J
    .locals 0

    .line 1
    int-to-long p0, p1

    .line 2
    return-wide p0
.end method

.method public final getItemViewType(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Lpyc;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    instance-of p0, p0, Lpyb;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    :goto_0
    return p0
.end method

.method public final getView(ILandroid/view/View;Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 27

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p3

    .line 4
    .line 5
    invoke-virtual/range {p0 .. p1}, Lpyc;->getItemViewType(I)I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v7, 0x0

    .line 10
    if-nez v2, :cond_1

    .line 11
    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    iget-object v2, v1, Lpyc;->d:Landroid/content/Context;

    .line 15
    .line 16
    sget v3, Lpyi;->a:I

    .line 17
    .line 18
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    const v3, 0x7f0e0571

    .line 23
    .line 24
    .line 25
    invoke-virtual {v2, v3, v0, v7}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Landroid/widget/TextView;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move-object/from16 v0, p2

    .line 33
    .line 34
    check-cast v0, Landroid/widget/TextView;

    .line 35
    .line 36
    :goto_0
    invoke-virtual/range {p0 .. p1}, Lpyc;->getItem(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Lpyb;

    .line 41
    .line 42
    iget-object v1, v1, Lpyb;->a:Ljava/lang/String;

    .line 43
    .line 44
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 45
    .line 46
    .line 47
    return-object v0

    .line 48
    :cond_1
    if-nez p2, :cond_2

    .line 49
    .line 50
    iget-object v2, v1, Lpyc;->d:Landroid/content/Context;

    .line 51
    .line 52
    iget v3, v1, Lpyc;->e:I

    .line 53
    .line 54
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    invoke-virtual {v2, v3, v0, v7}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    move-object v8, v0

    .line 63
    goto :goto_1

    .line 64
    :cond_2
    move-object/from16 v8, p2

    .line 65
    .line 66
    :goto_1
    invoke-static {}, Lpyi;->b()Z

    .line 67
    .line 68
    .line 69
    move-result v9

    .line 70
    const v0, 0x7f0b06f4

    .line 71
    .line 72
    .line 73
    invoke-virtual {v8, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    check-cast v0, Landroid/widget/TextView;

    .line 78
    .line 79
    const v2, 0x7f0b06f5

    .line 80
    .line 81
    .line 82
    invoke-virtual {v8, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    check-cast v2, Landroid/widget/TextView;

    .line 87
    .line 88
    const/4 v10, 0x0

    .line 89
    if-eqz v9, :cond_3

    .line 90
    .line 91
    const v3, 0x7f0b06f3

    .line 92
    .line 93
    .line 94
    invoke-virtual {v8, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    check-cast v3, Landroid/widget/TextView;

    .line 99
    .line 100
    goto :goto_2

    .line 101
    :cond_3
    move-object v3, v10

    .line 102
    :goto_2
    new-instance v11, Lpyh;

    .line 103
    .line 104
    invoke-direct {v11, v0, v2, v3}, Lpyh;-><init>(Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/TextView;)V

    .line 105
    .line 106
    .line 107
    const v12, 0x7f0b06f6

    .line 108
    .line 109
    .line 110
    invoke-virtual {v8, v12}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    move-object v13, v0

    .line 115
    check-cast v13, Landroid/widget/Checkable;

    .line 116
    .line 117
    invoke-virtual {v2, v7}, Landroid/widget/TextView;->setVisibility(I)V

    .line 118
    .line 119
    .line 120
    invoke-virtual/range {p0 .. p1}, Lpyc;->getItem(I)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    instance-of v2, v0, Lpho;

    .line 125
    .line 126
    const/4 v14, 0x1

    .line 127
    const/16 v15, 0x8

    .line 128
    .line 129
    if-eqz v2, :cond_6

    .line 130
    .line 131
    check-cast v0, Lpho;

    .line 132
    .line 133
    iget-object v2, v11, Lpyh;->a:Landroid/widget/TextView;

    .line 134
    .line 135
    invoke-interface {v0, v14}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 140
    .line 141
    .line 142
    const/4 v2, 0x2

    .line 143
    invoke-interface {v0, v2}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    invoke-static {}, Lpyi;->b()Z

    .line 148
    .line 149
    .line 150
    move-result v3

    .line 151
    if-eqz v3, :cond_4

    .line 152
    .line 153
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 154
    .line 155
    .line 156
    move-result v4

    .line 157
    if-eqz v4, :cond_4

    .line 158
    .line 159
    iget-object v2, v11, Lpyh;->b:Landroid/widget/TextView;

    .line 160
    .line 161
    invoke-virtual {v2, v15}, Landroid/widget/TextView;->setVisibility(I)V

    .line 162
    .line 163
    .line 164
    goto :goto_3

    .line 165
    :cond_4
    iget-object v4, v11, Lpyh;->b:Landroid/widget/TextView;

    .line 166
    .line 167
    invoke-virtual {v4, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 168
    .line 169
    .line 170
    if-eqz v3, :cond_5

    .line 171
    .line 172
    :goto_3
    invoke-interface {v0}, Lpho;->p()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    invoke-static {v11, v2}, Lpyi;->a(Lpyh;Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    :cond_5
    iget-object v1, v1, Lpyc;->f:Lpho;

    .line 180
    .line 181
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 182
    .line 183
    .line 184
    move-result v0

    .line 185
    invoke-interface {v13, v0}, Landroid/widget/Checkable;->setChecked(Z)V

    .line 186
    .line 187
    .line 188
    goto/16 :goto_8

    .line 189
    .line 190
    :cond_6
    instance-of v2, v0, Lskq;

    .line 191
    .line 192
    if-eqz v2, :cond_12

    .line 193
    .line 194
    check-cast v0, Lskq;

    .line 195
    .line 196
    iget-object v2, v0, Lskq;->a:Landroid/view/inputmethod/InputMethodInfo;

    .line 197
    .line 198
    iget-object v3, v0, Lskq;->b:Landroid/view/inputmethod/InputMethodSubtype;

    .line 199
    .line 200
    iget-object v0, v1, Lpyc;->d:Landroid/content/Context;

    .line 201
    .line 202
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 203
    .line 204
    .line 205
    move-result-object v4

    .line 206
    move-object v5, v2

    .line 207
    move-object v2, v3

    .line 208
    invoke-virtual {v5}, Landroid/view/inputmethod/InputMethodInfo;->getPackageName()Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v3

    .line 212
    if-eqz v2, :cond_8

    .line 213
    .line 214
    invoke-static {v2}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InputMethodSubtype;)Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v18

    .line 218
    invoke-static/range {v18 .. v18}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 219
    .line 220
    .line 221
    move-result v0

    .line 222
    const-string v22, "InputMethodSubtypeUtil.java"

    .line 223
    .line 224
    if-nez v0, :cond_7

    .line 225
    .line 226
    :try_start_0
    invoke-static/range {v18 .. v18}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 227
    .line 228
    .line 229
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 230
    goto :goto_4

    .line 231
    :catch_0
    move-exception v0

    .line 232
    move-object/from16 v23, v0

    .line 233
    .line 234
    sget-object v0, Lsks;->a:Lxhg;

    .line 235
    .line 236
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 237
    .line 238
    .line 239
    move-result-object v16

    .line 240
    const-string v17, "fail to get language tag for %s"

    .line 241
    .line 242
    const/16 v21, 0x62

    .line 243
    .line 244
    const-string v19, "com/google/android/libraries/inputmethod/utils/InputMethodSubtypeUtil"

    .line 245
    .line 246
    const-string v20, "getLanguageTagCompat"

    .line 247
    .line 248
    invoke-static/range {v16 .. v23}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 249
    .line 250
    .line 251
    :cond_7
    invoke-virtual {v2}, Landroid/view/inputmethod/InputMethodSubtype;->getLocale()Ljava/lang/String;

    .line 252
    .line 253
    .line 254
    move-result-object v21

    .line 255
    invoke-static/range {v21 .. v21}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 256
    .line 257
    .line 258
    move-result v0

    .line 259
    if-nez v0, :cond_8

    .line 260
    .line 261
    :try_start_1
    invoke-static/range {v21 .. v21}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 262
    .line 263
    .line 264
    move-result-object v0
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 265
    goto :goto_4

    .line 266
    :catch_1
    move-exception v0

    .line 267
    move-object/from16 v26, v0

    .line 268
    .line 269
    sget-object v0, Lsks;->a:Lxhg;

    .line 270
    .line 271
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object v19

    .line 275
    const-string v20, "fail to get language tag for %s"

    .line 276
    .line 277
    const/16 v24, 0x6b

    .line 278
    .line 279
    move-object/from16 v25, v22

    .line 280
    .line 281
    const-string v22, "com/google/android/libraries/inputmethod/utils/InputMethodSubtypeUtil"

    .line 282
    .line 283
    const-string v23, "getLanguageTagCompat"

    .line 284
    .line 285
    invoke-static/range {v19 .. v26}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 286
    .line 287
    .line 288
    :cond_8
    move-object v0, v10

    .line 289
    :goto_4
    iget-object v6, v1, Lpyc;->d:Landroid/content/Context;

    .line 290
    .line 291
    if-eqz v0, :cond_9

    .line 292
    .line 293
    invoke-static {v6, v0}, Lslj;->c(Landroid/content/Context;Lskw;)Landroid/content/Context;

    .line 294
    .line 295
    .line 296
    move-result-object v6

    .line 297
    :cond_9
    invoke-static {v6, v3}, Lpjh;->aL(Landroid/content/Context;Ljava/lang/String;)Landroid/content/res/Resources;

    .line 298
    .line 299
    .line 300
    move-result-object v6

    .line 301
    invoke-virtual {v5}, Landroid/view/inputmethod/InputMethodInfo;->getServiceInfo()Landroid/content/pm/ServiceInfo;

    .line 302
    .line 303
    .line 304
    move-result-object v14

    .line 305
    iget-object v14, v14, Landroid/content/pm/ServiceInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 306
    .line 307
    move-object v12, v14

    .line 308
    move-object v14, v5

    .line 309
    move-object v5, v6

    .line 310
    move-object v6, v12

    .line 311
    move-object v12, v4

    .line 312
    move-object v4, v0

    .line 313
    invoke-direct/range {v1 .. v6}, Lpyc;->c(Landroid/view/inputmethod/InputMethodSubtype;Ljava/lang/String;Lskw;Landroid/content/res/Resources;Landroid/content/pm/ApplicationInfo;)Ljava/lang/CharSequence;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    invoke-static {}, Lpyi;->b()Z

    .line 318
    .line 319
    .line 320
    move-result v16

    .line 321
    if-eqz v16, :cond_10

    .line 322
    .line 323
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 324
    .line 325
    .line 326
    move-result v16

    .line 327
    if-eqz v16, :cond_a

    .line 328
    .line 329
    iget-object v0, v11, Lpyh;->a:Landroid/widget/TextView;

    .line 330
    .line 331
    invoke-static {v14, v3, v4, v5, v12}, Lpyc;->b(Landroid/view/inputmethod/InputMethodInfo;Ljava/lang/String;Lskw;Landroid/content/res/Resources;Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;

    .line 332
    .line 333
    .line 334
    move-result-object v1

    .line 335
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 336
    .line 337
    .line 338
    iget-object v0, v11, Lpyh;->b:Landroid/widget/TextView;

    .line 339
    .line 340
    invoke-virtual {v0, v15}, Landroid/widget/TextView;->setVisibility(I)V

    .line 341
    .line 342
    .line 343
    goto/16 :goto_6

    .line 344
    .line 345
    :cond_a
    iget-object v1, v1, Lpyc;->d:Landroid/content/Context;

    .line 346
    .line 347
    invoke-static {v2, v1, v6}, Lnrp;->B(Landroid/view/inputmethod/InputMethodSubtype;Landroid/content/Context;Landroid/content/pm/ApplicationInfo;)Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object v1

    .line 351
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    if-nez v1, :cond_b

    .line 356
    .line 357
    new-instance v1, Lpyd;

    .line 358
    .line 359
    invoke-direct {v1, v0, v10}, Lpyd;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    goto :goto_5

    .line 363
    :cond_b
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 364
    .line 365
    .line 366
    move-result-object v1

    .line 367
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 368
    .line 369
    .line 370
    move-result v3

    .line 371
    if-eqz v3, :cond_c

    .line 372
    .line 373
    new-instance v1, Lpyd;

    .line 374
    .line 375
    invoke-direct {v1, v0, v10}, Lpyd;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 376
    .line 377
    .line 378
    goto :goto_5

    .line 379
    :cond_c
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 380
    .line 381
    .line 382
    move-result-object v0

    .line 383
    new-instance v3, Ljava/lang/StringBuilder;

    .line 384
    .line 385
    const-string v5, "("

    .line 386
    .line 387
    invoke-direct {v3, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 391
    .line 392
    .line 393
    const/16 v5, 0x29

    .line 394
    .line 395
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 396
    .line 397
    .line 398
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 399
    .line 400
    .line 401
    move-result-object v3

    .line 402
    invoke-static {v0, v3}, Lnrp;->C(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object v3

    .line 406
    if-nez v3, :cond_d

    .line 407
    .line 408
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 409
    .line 410
    .line 411
    move-result-object v3

    .line 412
    const-string v5, "- "

    .line 413
    .line 414
    invoke-virtual {v5, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 415
    .line 416
    .line 417
    move-result-object v3

    .line 418
    invoke-static {v0, v3}, Lnrp;->C(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 419
    .line 420
    .line 421
    move-result-object v3

    .line 422
    if-nez v3, :cond_d

    .line 423
    .line 424
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 425
    .line 426
    .line 427
    move-result v3

    .line 428
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 429
    .line 430
    .line 431
    move-result v5

    .line 432
    if-le v3, v5, :cond_e

    .line 433
    .line 434
    invoke-static {v0, v1}, Lnrp;->C(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 435
    .line 436
    .line 437
    move-result-object v3

    .line 438
    if-eqz v3, :cond_e

    .line 439
    .line 440
    :cond_d
    move-object v0, v3

    .line 441
    :cond_e
    new-instance v3, Lpyd;

    .line 442
    .line 443
    invoke-direct {v3, v0, v1}, Lpyd;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 444
    .line 445
    .line 446
    move-object v1, v3

    .line 447
    :goto_5
    iget-object v0, v11, Lpyh;->a:Landroid/widget/TextView;

    .line 448
    .line 449
    iget-object v3, v1, Lpyd;->a:Ljava/lang/String;

    .line 450
    .line 451
    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 452
    .line 453
    .line 454
    iget-object v0, v1, Lpyd;->b:Ljava/lang/String;

    .line 455
    .line 456
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 457
    .line 458
    .line 459
    move-result v1

    .line 460
    iget-object v3, v11, Lpyh;->b:Landroid/widget/TextView;

    .line 461
    .line 462
    if-eqz v1, :cond_f

    .line 463
    .line 464
    invoke-virtual {v3, v15}, Landroid/widget/TextView;->setVisibility(I)V

    .line 465
    .line 466
    .line 467
    goto :goto_6

    .line 468
    :cond_f
    invoke-virtual {v3, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 469
    .line 470
    .line 471
    :goto_6
    invoke-static {v2, v4}, Lnrp;->A(Landroid/view/inputmethod/InputMethodSubtype;Lskw;)Ljava/lang/String;

    .line 472
    .line 473
    .line 474
    move-result-object v0

    .line 475
    invoke-static {v11, v0}, Lpyi;->a(Lpyh;Ljava/lang/String;)V

    .line 476
    .line 477
    .line 478
    goto :goto_7

    .line 479
    :cond_10
    invoke-static {v14, v3, v4, v5, v12}, Lpyc;->b(Landroid/view/inputmethod/InputMethodInfo;Ljava/lang/String;Lskw;Landroid/content/res/Resources;Landroid/content/pm/PackageManager;)Ljava/lang/CharSequence;

    .line 480
    .line 481
    .line 482
    move-result-object v1

    .line 483
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 484
    .line 485
    .line 486
    move-result v2

    .line 487
    iget-object v3, v11, Lpyh;->a:Landroid/widget/TextView;

    .line 488
    .line 489
    if-eqz v2, :cond_11

    .line 490
    .line 491
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 492
    .line 493
    .line 494
    iget-object v0, v11, Lpyh;->b:Landroid/widget/TextView;

    .line 495
    .line 496
    invoke-virtual {v0, v15}, Landroid/widget/TextView;->setVisibility(I)V

    .line 497
    .line 498
    .line 499
    goto :goto_7

    .line 500
    :cond_11
    invoke-virtual {v3, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 501
    .line 502
    .line 503
    iget-object v0, v11, Lpyh;->b:Landroid/widget/TextView;

    .line 504
    .line 505
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 506
    .line 507
    .line 508
    :goto_7
    invoke-interface {v13, v7}, Landroid/widget/Checkable;->setChecked(Z)V

    .line 509
    .line 510
    .line 511
    :cond_12
    :goto_8
    if-eqz v9, :cond_15

    .line 512
    .line 513
    invoke-interface {v13}, Landroid/widget/Checkable;->isChecked()Z

    .line 514
    .line 515
    .line 516
    move-result v0

    .line 517
    const v1, 0x7f0b06f6

    .line 518
    .line 519
    .line 520
    invoke-virtual {v8, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 521
    .line 522
    .line 523
    move-result-object v1

    .line 524
    if-nez v1, :cond_13

    .line 525
    .line 526
    move-object v1, v8

    .line 527
    :cond_13
    const/4 v2, 0x1

    .line 528
    if-eq v2, v0, :cond_14

    .line 529
    .line 530
    const v0, 0x7f08062a

    .line 531
    .line 532
    .line 533
    goto :goto_9

    .line 534
    :cond_14
    const v0, 0x7f080629

    .line 535
    .line 536
    .line 537
    :goto_9
    invoke-virtual {v1, v0}, Landroid/view/View;->setBackgroundResource(I)V

    .line 538
    .line 539
    .line 540
    :cond_15
    move-object v0, v8

    .line 541
    return-object v0
.end method

.method public final getViewTypeCount()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method

.method public final isEnabled(I)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpyc;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    instance-of p0, p0, Lpyb;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
