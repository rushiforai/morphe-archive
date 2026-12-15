.class public final Ljaj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lrfj;

.field private static final b:Lxhg;

.field private static final c:Lrfj;

.field private static final d:Lrfj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/EmojiKitchenSearchEngineHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljaj;->b:Lxhg;

    .line 8
    .line 9
    sget-object v0, Ljas;->r:Lomh;

    .line 10
    .line 11
    invoke-static {v0}, Lrfj;->a(Lomh;)Lrfj;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Ljaj;->c:Lrfj;

    .line 16
    .line 17
    sget-object v0, Ljas;->z:Lomh;

    .line 18
    .line 19
    invoke-static {v0}, Lrfj;->a(Lomh;)Lrfj;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Ljaj;->d:Lrfj;

    .line 24
    .line 25
    sget-object v0, Ljas;->A:Lomh;

    .line 26
    .line 27
    invoke-static {v0}, Lrfj;->a(Lomh;)Lrfj;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Ljaj;->a:Lrfj;

    .line 32
    .line 33
    return-void
.end method

.method public static a()Ljag;
    .locals 2

    .line 1
    sget-object v0, Ljaj;->d:Lrfj;

    .line 2
    .line 3
    invoke-virtual {v0}, Lrfj;->m()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    sget-object v1, Ljaj;->c:Lrfj;

    .line 8
    .line 9
    invoke-virtual {v1}, Lrfj;->m()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    sget-object v0, Ljah;->d:Ljah;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    sget-object v0, Ljah;->e:Ljah;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    if-eqz v1, :cond_2

    .line 24
    .line 25
    sget-object v0, Ljah;->c:Ljah;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    sget-object v0, Ljah;->a:Ljah;

    .line 29
    .line 30
    :goto_0
    new-instance v1, Ljag;

    .line 31
    .line 32
    invoke-direct {v1, v0}, Ljag;-><init>(Ljah;)V

    .line 33
    .line 34
    .line 35
    return-object v1
.end method

.method public static b(Landroid/content/Context;)Ljbb;
    .locals 1

    .line 1
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-class v0, Ljbb;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljbb;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0}, Ljbb;->b()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :cond_1
    return-object p0
.end method

.method public static c(Lnvs;)Ljqu;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lnvs;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-ne p0, v0, :cond_0

    .line 9
    .line 10
    sget-object p0, Ljqu;->c:Ljqu;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-direct {p0, v0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 17
    .line 18
    .line 19
    throw p0

    .line 20
    :cond_1
    sget-object p0, Ljqu;->b:Ljqu;

    .line 21
    .line 22
    :goto_0
    return-object p0
.end method

.method public static d(Ljava/util/List;)Lwrk;
    .locals 2

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x2

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    sget-object p0, Lwpr;->a:Lwpr;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v0, 0x0

    .line 12
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Ljava/lang/String;

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Ljava/lang/String;

    .line 24
    .line 25
    new-instance v1, Ljava/lang/StringBuilder;

    .line 26
    .line 27
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const/16 v0, 0x5f

    .line 34
    .line 35
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    :goto_0
    return-object p0
.end method

.method public static e(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Lywy;Ljqu;)Lywy;
    .locals 7

    .line 1
    iget-object v0, p3, Lywy;->b:Laaxu;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_8

    .line 8
    .line 9
    invoke-static {p0}, Ljwl;->b(Landroid/content/Context;)Ljeo;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    sget-object p0, Lxed;->a:Lwyx;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-interface {p0, p1, p2, p4}, Ljeo;->b(Ljava/util/Locale;Ljava/lang/String;Ljqu;)Lwrk;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    sget-object p1, Lxed;->a:Lwyx;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lwyx;

    .line 29
    .line 30
    :goto_0
    sget-object p1, Lywy;->a:Lywy;

    .line 31
    .line 32
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    iget-object p2, p3, Lywy;->b:Laaxu;

    .line 37
    .line 38
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object p2

    .line 42
    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result p3

    .line 46
    if-eqz p3, :cond_7

    .line 47
    .line 48
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p3

    .line 52
    check-cast p3, Lywx;

    .line 53
    .line 54
    iget-object p4, p3, Lywx;->d:Laaxu;

    .line 55
    .line 56
    invoke-interface {p4}, Ljava/util/List;->size()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    const/4 v1, 0x2

    .line 61
    if-eq v0, v1, :cond_1

    .line 62
    .line 63
    sget-object p4, Lwpr;->a:Lwpr;

    .line 64
    .line 65
    goto :goto_3

    .line 66
    :cond_1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    const/4 v1, 0x0

    .line 71
    move v2, v1

    .line 72
    :goto_2
    if-ge v2, v0, :cond_5

    .line 73
    .line 74
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    check-cast v3, Ljqq;

    .line 79
    .line 80
    iget-object v4, v3, Ljqq;->b:Laaxu;

    .line 81
    .line 82
    invoke-interface {v4}, Laaxu;->size()I

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    const/4 v5, 0x1

    .line 87
    if-ne v4, v5, :cond_3

    .line 88
    .line 89
    iget-object v4, v3, Ljqq;->b:Laaxu;

    .line 90
    .line 91
    invoke-interface {v4, v1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    check-cast v4, Ljava/lang/String;

    .line 96
    .line 97
    invoke-interface {p4, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v6

    .line 101
    check-cast v6, Ljava/lang/CharSequence;

    .line 102
    .line 103
    invoke-static {v4, v6}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 104
    .line 105
    .line 106
    move-result v6

    .line 107
    if-nez v6, :cond_2

    .line 108
    .line 109
    invoke-interface {p4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v5

    .line 113
    check-cast v5, Ljava/lang/CharSequence;

    .line 114
    .line 115
    invoke-static {v4, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 116
    .line 117
    .line 118
    move-result v4

    .line 119
    if-eqz v4, :cond_3

    .line 120
    .line 121
    :cond_2
    sget-object p4, Lwpr;->a:Lwpr;

    .line 122
    .line 123
    goto :goto_3

    .line 124
    :cond_3
    iget-object v3, v3, Ljqq;->b:Laaxu;

    .line 125
    .line 126
    invoke-interface {v3, p4}, Ljava/util/List;->containsAll(Ljava/util/Collection;)Z

    .line 127
    .line 128
    .line 129
    move-result v3

    .line 130
    add-int/lit8 v2, v2, 0x1

    .line 131
    .line 132
    if-eqz v3, :cond_4

    .line 133
    .line 134
    sget-object p4, Lwpr;->a:Lwpr;

    .line 135
    .line 136
    goto :goto_3

    .line 137
    :cond_4
    goto :goto_2

    .line 138
    :cond_5
    invoke-static {p4}, Ljaj;->d(Ljava/util/List;)Lwrk;

    .line 139
    .line 140
    .line 141
    move-result-object p4

    .line 142
    :goto_3
    invoke-virtual {p4}, Lwrk;->f()Z

    .line 143
    .line 144
    .line 145
    move-result p4

    .line 146
    if-eqz p4, :cond_6

    .line 147
    .line 148
    invoke-virtual {p1, p3}, Laawz;->bC(Lywx;)V

    .line 149
    .line 150
    .line 151
    :cond_6
    goto :goto_1

    .line 152
    :cond_7
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    move-object p3, p0

    .line 157
    check-cast p3, Lywy;

    .line 158
    .line 159
    :cond_8
    return-object p3
.end method

.method public static f(Landroid/content/Context;)Z
    .locals 5

    .line 1
    invoke-static {p0}, Ljwl;->g(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    invoke-static {p0}, Ljaj;->b(Landroid/content/Context;)Ljbb;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const-string v2, "areGemmaEngineDependenciesReady"

    .line 13
    .line 14
    const-string v3, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/EmojiKitchenSearchEngineHelper"

    .line 15
    .line 16
    const-string v4, "EmojiKitchenSearchEngineHelper.java"

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    sget-object p0, Ljaj;->b:Lxhg;

    .line 21
    .line 22
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const/16 v0, 0xb7

    .line 29
    .line 30
    invoke-interface {p0, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lxhd;

    .line 35
    .line 36
    const-string v0, "Emoji Kitchen on-device ScaM engine is not available."

    .line 37
    .line 38
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-static {p0}, Ljwl;->a(Landroid/content/Context;)Lfoe;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    if-nez p0, :cond_1

    .line 47
    .line 48
    sget-object p0, Ljaj;->b:Lxhg;

    .line 49
    .line 50
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lxhd;

    .line 55
    .line 56
    const/16 v0, 0xbb

    .line 57
    .line 58
    invoke-interface {p0, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Lxhd;

    .line 63
    .line 64
    const-string v0, "Text embedding service module is not available."

    .line 65
    .line 66
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    const/4 v1, 0x1

    .line 71
    :cond_2
    :goto_0
    return v1
.end method
