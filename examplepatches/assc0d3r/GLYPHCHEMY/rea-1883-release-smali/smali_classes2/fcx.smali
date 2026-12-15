.class public final Lfcx;
.super Lrah;
.source "PG"


# instance fields
.field final synthetic a:Landroid/database/MatrixCursor;

.field final synthetic b:Lqzu;

.field final synthetic c:Ljava/lang/StringBuilder;

.field final synthetic d:Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;

.field private final e:Ljava/util/ArrayDeque;

.field private final f:Lgna;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;Landroid/content/Context;Landroid/database/MatrixCursor;Lqzu;Ljava/lang/StringBuilder;)V
    .locals 0

    .line 1
    iput-object p3, p0, Lfcx;->a:Landroid/database/MatrixCursor;

    .line 2
    .line 3
    iput-object p4, p0, Lfcx;->b:Lqzu;

    .line 4
    .line 5
    iput-object p5, p0, Lfcx;->c:Ljava/lang/StringBuilder;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lfcx;->d:Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;

    .line 11
    .line 12
    invoke-direct {p0, p2}, Lrah;-><init>(Landroid/content/Context;)V

    .line 13
    .line 14
    .line 15
    new-instance p1, Ljava/util/ArrayDeque;

    .line 16
    .line 17
    invoke-direct {p1}, Ljava/util/ArrayDeque;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lfcx;->e:Ljava/util/ArrayDeque;

    .line 21
    .line 22
    new-instance p1, Lgna;

    .line 23
    .line 24
    const/4 p2, 0x0

    .line 25
    invoke-direct {p1, p2, p2}, Lgna;-><init>([B[B)V

    .line 26
    .line 27
    .line 28
    iput-object p1, p0, Lfcx;->f:Lgna;

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final a(Landroidx/preference/Preference;Landroidx/preference/PreferenceScreen;)V
    .locals 1

    .line 1
    iget-object p2, p0, Lfcx;->f:Lgna;

    .line 2
    .line 3
    invoke-virtual {p2, p1}, Lgna;->g(Landroidx/preference/Preference;)V

    .line 4
    .line 5
    .line 6
    iget-object p2, p0, Lfcx;->c:Ljava/lang/StringBuilder;

    .line 7
    .line 8
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->length()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iget-object p0, p0, Lfcx;->e:Ljava/util/ArrayDeque;

    .line 17
    .line 18
    invoke-virtual {p0, v0}, Ljava/util/ArrayDeque;->push(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    const-string p0, " > "

    .line 24
    .line 25
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {p1}, Landroidx/preference/Preference;->v()Ljava/lang/CharSequence;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final b(Landroidx/preference/PreferenceScreen;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lfcx;->f:Lgna;

    .line 2
    .line 3
    invoke-virtual {p1}, Lgna;->h()V

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Lfcx;->e:Ljava/util/ArrayDeque;

    .line 7
    .line 8
    invoke-virtual {p1}, Ljava/util/ArrayDeque;->getFirst()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    iget-object p0, p0, Lfcx;->c:Ljava/lang/StringBuilder;

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1}, Ljava/util/ArrayDeque;->pop()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final c(Landroidx/preference/Preference;)V
    .locals 10

    .line 1
    invoke-static {p1}, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->a(Landroidx/preference/Preference;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-object v0, p0, Lfcx;->f:Lgna;

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Lgna;->f(Landroidx/preference/Preference;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v1, p0, Lfcx;->a:Landroid/database/MatrixCursor;

    .line 14
    .line 15
    iget-object v2, p0, Lfcx;->d:Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;

    .line 16
    .line 17
    iget-object v3, p0, Lfcx;->b:Lqzu;

    .line 18
    .line 19
    iget-object p0, p0, Lfcx;->c:Ljava/lang/StringBuilder;

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->getContext()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    sget-object v5, Lwjf;->a:[Ljava/lang/String;

    .line 30
    .line 31
    const/16 v5, 0x10

    .line 32
    .line 33
    new-array v5, v5, [Ljava/lang/Object;

    .line 34
    .line 35
    const/4 v6, 0x0

    .line 36
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 37
    .line 38
    .line 39
    move-result-object v7

    .line 40
    aput-object v7, v5, v6

    .line 41
    .line 42
    const/4 v6, 0x1

    .line 43
    invoke-virtual {p1}, Landroidx/preference/Preference;->v()Ljava/lang/CharSequence;

    .line 44
    .line 45
    .line 46
    move-result-object v8

    .line 47
    aput-object v8, v5, v6

    .line 48
    .line 49
    invoke-virtual {p1}, Landroidx/preference/Preference;->m()Ljava/lang/CharSequence;

    .line 50
    .line 51
    .line 52
    move-result-object v6

    .line 53
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 54
    .line 55
    .line 56
    move-result v8

    .line 57
    if-nez v8, :cond_0

    .line 58
    .line 59
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v8

    .line 63
    const-string v9, "%s"

    .line 64
    .line 65
    invoke-virtual {v9, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v8

    .line 69
    if-nez v8, :cond_0

    .line 70
    .line 71
    const/4 v8, 0x2

    .line 72
    aput-object v6, v5, v8

    .line 73
    .line 74
    :cond_0
    const/4 v6, 0x6

    .line 75
    aput-object p0, v5, v6

    .line 76
    .line 77
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/settings/widget/ExtendedPreference;

    .line 78
    .line 79
    if-eqz p0, :cond_1

    .line 80
    .line 81
    move-object p0, p1

    .line 82
    check-cast p0, Lcom/google/android/libraries/inputmethod/settings/widget/ExtendedPreference;

    .line 83
    .line 84
    iget p0, p0, Lcom/google/android/libraries/inputmethod/settings/widget/ExtendedPreference;->a:I

    .line 85
    .line 86
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    const/16 v6, 0x8

    .line 91
    .line 92
    aput-object p0, v5, v6

    .line 93
    .line 94
    :cond_1
    const/16 p0, 0x9

    .line 95
    .line 96
    const-string v6, "android.intent.action.MAIN"

    .line 97
    .line 98
    aput-object v6, v5, p0

    .line 99
    .line 100
    const/16 p0, 0xa

    .line 101
    .line 102
    invoke-virtual {v4}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v6

    .line 106
    aput-object v6, v5, p0

    .line 107
    .line 108
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    const/16 v3, 0xb

    .line 117
    .line 118
    aput-object p0, v5, v3

    .line 119
    .line 120
    const/16 p0, 0xc

    .line 121
    .line 122
    aput-object v0, v5, p0

    .line 123
    .line 124
    iget-object p0, v2, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->c:Lwze;

    .line 125
    .line 126
    iget-object p1, p1, Landroidx/preference/Preference;->r:Ljava/lang/String;

    .line 127
    .line 128
    invoke-virtual {p0, p1, v7}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    check-cast p0, Ljava/lang/Integer;

    .line 133
    .line 134
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    if-eqz p0, :cond_2

    .line 139
    .line 140
    const/4 p1, 0x5

    .line 141
    invoke-virtual {v4, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    aput-object p0, v5, p1

    .line 146
    .line 147
    :cond_2
    invoke-virtual {v1, v5}, Landroid/database/MatrixCursor;->addRow([Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    :cond_3
    return-void
.end method
