.class public final Lgge;
.super Lojv;
.source "PG"

# interfaces
.implements Lgfq;
.implements Lpjm;
.implements Lojl;


# static fields
.field public static final a:Lxhg;

.field private static final i:Lomh;

.field private static final j:Lomh;


# instance fields
.field public final b:Lqhw;

.field public c:Z

.field public d:Lrbk;

.field public e:Lgfu;

.field public f:I

.field public g:I

.field public h:Lggv;

.field private final k:Lqhs;

.field private l:Lggi;

.field private final m:Landroid/graphics/Rect;

.field private n:Z

.field private o:Lpvy;

.field private final p:Lpgl;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgge;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "skip_autofill_smart_reply_with_screen_context_consent"

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lgge;->i:Lomh;

    .line 17
    .line 18
    const-string v0, "device_intelligence_min_gms_version_supported"

    .line 19
    .line 20
    const-wide/16 v1, -0x1

    .line 21
    .line 22
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lgge;->j:Lomh;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>(Lqhw;Lqhs;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Rect;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lgge;->m:Landroid/graphics/Rect;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Lgge;->f:I

    .line 13
    .line 14
    new-instance v0, Lggb;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lggb;-><init>(Lgge;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lgge;->p:Lpgl;

    .line 20
    .line 21
    iput-object p1, p0, Lgge;->b:Lqhw;

    .line 22
    .line 23
    iput-object p2, p0, Lgge;->k:Lqhs;

    .line 24
    .line 25
    return-void
.end method

.method static A(Landroid/content/Context;)Z
    .locals 5

    .line 1
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    sget-object v2, Lmsa;->b:Lmsa;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    if-ne v0, v2, :cond_1

    .line 13
    .line 14
    const v2, 0x7f140a85

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1, v2, v3}, Lcgm;->x(IZ)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/4 v4, 0x1

    .line 22
    if-eqz v2, :cond_0

    .line 23
    .line 24
    invoke-static {p0, v1, v0}, Lpjh;->as(Landroid/content/Context;Lqzm;Lmsa;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    :cond_0
    move v3, v4

    .line 31
    :cond_1
    return v3
.end method

.method private static B(Landroid/content/Context;)I
    .locals 2

    .line 1
    const v0, 0x7f0401ed

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-static {p0, v0, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method private static C(Landroid/content/Context;)I
    .locals 2

    .line 1
    const v0, 0x7f04009e

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-static {p0, v0, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method private static D(Landroid/view/inputmethod/InlineSuggestionInfo;)Lrbl;
    .locals 3

    .line 1
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionInfo;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const v2, 0x4757205d

    .line 10
    .line 11
    .line 12
    if-eq v1, v2, :cond_8

    .line 13
    .line 14
    const v2, 0x614b251e

    .line 15
    .line 16
    .line 17
    if-ne v1, v2, :cond_9

    .line 18
    .line 19
    const-string v1, "android:platform"

    .line 20
    .line 21
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_9

    .line 26
    .line 27
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionInfo;)[Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    if-eqz p0, :cond_7

    .line 32
    .line 33
    array-length v0, p0

    .line 34
    if-lez v0, :cond_7

    .line 35
    .line 36
    invoke-static {p0}, Lxaf;->o([Ljava/lang/Object;)Lxaf;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    const-string v0, "aiai"

    .line 41
    .line 42
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    const/4 v1, 0x0

    .line 47
    if-eqz v0, :cond_6

    .line 48
    .line 49
    const-string v0, "smartReply"

    .line 50
    .line 51
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-eqz v0, :cond_0

    .line 56
    .line 57
    sget-object v1, Lrbl;->g:Lrbl;

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    const-string v0, "smartReplyAICore"

    .line 61
    .line 62
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_1

    .line 67
    .line 68
    sget-object v1, Lrbl;->h:Lrbl;

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    const-string v0, "screenshotMemory"

    .line 72
    .line 73
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-eqz v0, :cond_2

    .line 78
    .line 79
    sget-object v1, Lrbl;->i:Lrbl;

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_2
    const-string v0, "personalContextTextSuggestion"

    .line 83
    .line 84
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    if-eqz v0, :cond_3

    .line 89
    .line 90
    sget-object v1, Lrbl;->j:Lrbl;

    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_3
    const-string v0, "personalContextActionSuggestion"

    .line 94
    .line 95
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-eqz v0, :cond_4

    .line 100
    .line 101
    sget-object v1, Lrbl;->k:Lrbl;

    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_4
    const-string v0, "personalContextTextPiiSuggestion"

    .line 105
    .line 106
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    if-eqz v0, :cond_5

    .line 111
    .line 112
    sget-object v1, Lrbl;->l:Lrbl;

    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_5
    const-string v0, "messageArmour"

    .line 116
    .line 117
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    if-eqz p0, :cond_6

    .line 122
    .line 123
    sget-object v1, Lrbl;->v:Lrbl;

    .line 124
    .line 125
    :cond_6
    :goto_0
    if-nez v1, :cond_a

    .line 126
    .line 127
    :cond_7
    sget-object v1, Lrbl;->f:Lrbl;

    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_8
    const-string p0, "android:autofill"

    .line 131
    .line 132
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result p0

    .line 136
    if-eqz p0, :cond_9

    .line 137
    .line 138
    sget-object v1, Lrbl;->d:Lrbl;

    .line 139
    .line 140
    goto :goto_1

    .line 141
    :cond_9
    sget-object v1, Lrbl;->a:Lrbl;

    .line 142
    .line 143
    :cond_a
    :goto_1
    return-object v1
.end method

.method private final E()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lgge;->v()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lgge;->x()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method private final F()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lgge;->n:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lgge;->g:I

    .line 6
    .line 7
    if-gtz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public static t(Landroid/content/Context;)Ljava/lang/String;
    .locals 10

    .line 1
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/autofill/AutofillManager;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const-string v0, "getAutofillServicePackageName"

    .line 14
    .line 15
    const-string v1, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 16
    .line 17
    const-string v2, ""

    .line 18
    .line 19
    const-string v8, "DeviceIntelligenceExtension.java"

    .line 20
    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    sget-object p0, Lgge;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const/16 v3, 0x2d6

    .line 32
    .line 33
    invoke-interface {p0, v1, v0, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string v0, "Failed to get autofill manager service"

    .line 40
    .line 41
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    :try_start_0
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/autofill/AutofillManager;)Landroid/content/ComponentName;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    if-nez p0, :cond_1

    .line 50
    .line 51
    sget-object p0, Lgge;->a:Lxhg;

    .line 52
    .line 53
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxhd;

    .line 58
    .line 59
    const/16 v3, 0x2de

    .line 60
    .line 61
    invoke-interface {p0, v1, v0, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lxhd;

    .line 66
    .line 67
    const-string v0, "Autofill ComponentName is null"

    .line 68
    .line 69
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_1
    invoke-virtual {p0}, Landroid/content/ComponentName;->getPackageName()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v2
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 77
    goto :goto_0

    .line 78
    :catch_0
    move-exception v0

    .line 79
    move-object p0, v0

    .line 80
    move-object v9, p0

    .line 81
    sget-object p0, Lgge;->a:Lxhg;

    .line 82
    .line 83
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    const-string v6, "getAutofillServicePackageName"

    .line 88
    .line 89
    const/16 v7, 0x2e3

    .line 90
    .line 91
    const-string v4, "getAutofillServiceComponentName failed"

    .line 92
    .line 93
    const-string v5, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 94
    .line 95
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 96
    .line 97
    .line 98
    :goto_0
    return-object v2
.end method

.method public static u()Ljava/lang/String;
    .locals 5

    .line 1
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lgge;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x9a

    .line 16
    .line 17
    const-string v2, "DeviceIntelligenceExtension.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 20
    .line 21
    const-string v4, "getCurrentAppPackageName"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "Current EditorInfo is null"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    const-string v0, ""

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-static {v0}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final c()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->hp()V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lgge;->p:Lpgl;

    .line 11
    .line 12
    invoke-virtual {v0}, Lpgl;->j()V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lgge;->h:Lggv;

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-object v2, v0, Lggv;->b:Lipn;

    .line 21
    .line 22
    invoke-virtual {v2}, Lipn;->d()V

    .line 23
    .line 24
    .line 25
    iget-object v2, v0, Lggv;->c:Lggw;

    .line 26
    .line 27
    invoke-virtual {v2}, Lggw;->e()V

    .line 28
    .line 29
    .line 30
    iput-object v1, v0, Lggv;->e:Landroid/view/View;

    .line 31
    .line 32
    invoke-static {}, Lggv;->a()V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lgge;->h:Lggv;

    .line 36
    .line 37
    :cond_1
    iget-object v0, p0, Lgge;->l:Lggi;

    .line 38
    .line 39
    if-eqz v0, :cond_2

    .line 40
    .line 41
    iget-object v2, p0, Lgge;->b:Lqhw;

    .line 42
    .line 43
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-interface {v2, v0}, Lqhw;->d(Ljava/util/Collection;)Lqhw;

    .line 52
    .line 53
    .line 54
    iput-object v1, p0, Lgge;->l:Lggi;

    .line 55
    .line 56
    :cond_2
    return-void
.end method

.method public final e(Landroid/content/Context;)Landroid/view/inputmethod/InlineSuggestionsRequest;
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lgge;->h:Lggv;

    .line 4
    .line 5
    const-string v2, "getInlineSuggestionsRequest"

    .line 6
    .line 7
    const-string v3, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 8
    .line 9
    const-string v5, "DeviceIntelligenceExtension.java"

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    sget-object v0, Lgge;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const/16 v1, 0xd9

    .line 22
    .line 23
    invoke-interface {v0, v3, v2, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "Inline suggestions disabled because of initialization problem"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    goto/16 :goto_1

    .line 35
    .line 36
    :cond_0
    invoke-virtual {v0}, Lojv;->af()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const-string v6, "com.google.android.gms"

    .line 41
    .line 42
    invoke-static {v1, v6}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 43
    .line 44
    .line 45
    move-result-wide v6

    .line 46
    const-wide/16 v8, -0x1

    .line 47
    .line 48
    cmp-long v1, v6, v8

    .line 49
    .line 50
    if-nez v1, :cond_1

    .line 51
    .line 52
    sget-object v1, Lgge;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Lxhd;

    .line 59
    .line 60
    const-string v6, "getInstalledGmsVersionCode"

    .line 61
    .line 62
    const/16 v7, 0xf9

    .line 63
    .line 64
    invoke-interface {v1, v3, v6, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    check-cast v1, Lxhd;

    .line 69
    .line 70
    const-string v6, "GMS package info query failed"

    .line 71
    .line 72
    invoke-interface {v1, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    move-wide v6, v8

    .line 76
    :cond_1
    sget-object v1, Lgge;->j:Lomh;

    .line 77
    .line 78
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    check-cast v1, Ljava/lang/Long;

    .line 83
    .line 84
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 85
    .line 86
    .line 87
    move-result-wide v8

    .line 88
    cmp-long v1, v6, v8

    .line 89
    .line 90
    if-gez v1, :cond_2

    .line 91
    .line 92
    sget-object v0, Lgge;->a:Lxhg;

    .line 93
    .line 94
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lxhd;

    .line 99
    .line 100
    const/16 v1, 0xdd

    .line 101
    .line 102
    invoke-interface {v0, v3, v2, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    check-cast v0, Lxhd;

    .line 107
    .line 108
    const-string v1, "Inline suggestions disabled because GMS version is too old"

    .line 109
    .line 110
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    goto :goto_1

    .line 114
    :cond_2
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    invoke-virtual {v1}, Loki;->dB()Lmrd;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    invoke-interface {v1}, Lmrd;->v()Z

    .line 123
    .line 124
    .line 125
    move-result v1

    .line 126
    if-nez v1, :cond_14

    .line 127
    .line 128
    invoke-static/range {p1 .. p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    const v6, 0x7f140a87

    .line 133
    .line 134
    .line 135
    const/4 v7, 0x0

    .line 136
    invoke-virtual {v1, v6, v7}, Lcgm;->x(IZ)Z

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    if-nez v1, :cond_4

    .line 141
    .line 142
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    const-class v6, Lmtq;

    .line 147
    .line 148
    invoke-virtual {v1, v6}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    check-cast v1, Lmtq;

    .line 153
    .line 154
    if-nez v1, :cond_3

    .line 155
    .line 156
    const/4 v1, 0x0

    .line 157
    goto :goto_0

    .line 158
    :cond_3
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    :goto_0
    invoke-static {v1}, Lmtq;->z(Lmsa;)Z

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    if-eqz v1, :cond_4

    .line 167
    .line 168
    sget-object v0, Lgge;->a:Lxhg;

    .line 169
    .line 170
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    check-cast v0, Lxhd;

    .line 175
    .line 176
    const/16 v1, 0xe6

    .line 177
    .line 178
    invoke-interface {v0, v3, v2, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    check-cast v0, Lxhd;

    .line 183
    .line 184
    const-string v1, "Inline suggestions disabled in virtual keyboard with suggestion strip disabled."

    .line 185
    .line 186
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    goto :goto_1

    .line 190
    :cond_4
    invoke-static/range {p1 .. p1}, Lpjh;->am(Landroid/content/Context;)Z

    .line 191
    .line 192
    .line 193
    move-result v1

    .line 194
    if-nez v1, :cond_5

    .line 195
    .line 196
    sget-object v0, Lgge;->a:Lxhg;

    .line 197
    .line 198
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    check-cast v0, Lxhd;

    .line 203
    .line 204
    const/16 v1, 0xeb

    .line 205
    .line 206
    invoke-interface {v0, v3, v2, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    check-cast v0, Lxhd;

    .line 211
    .line 212
    const-string v1, "Inline suggestions disabled in stylus mode or vertical PK/Voice toolbar"

    .line 213
    .line 214
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    :goto_1
    const/4 v4, 0x0

    .line 218
    return-object v4

    .line 219
    :cond_5
    iget-object v1, v0, Lgge;->b:Lqhw;

    .line 220
    .line 221
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    const v3, 0x7f070932

    .line 226
    .line 227
    .line 228
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 229
    .line 230
    .line 231
    move-result v2

    .line 232
    sget v5, Lslw;->a:I

    .line 233
    .line 234
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 235
    .line 236
    .line 237
    move-result-object v5

    .line 238
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 239
    .line 240
    .line 241
    move-result-object v6

    .line 242
    invoke-virtual {v6}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 243
    .line 244
    .line 245
    move-result-object v6

    .line 246
    const v8, 0x7f0401ed

    .line 247
    .line 248
    .line 249
    const/4 v9, 0x0

    .line 250
    invoke-static {v5, v6, v8, v9}, Lslw;->c(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;IF)F

    .line 251
    .line 252
    .line 253
    move-result v5

    .line 254
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 255
    .line 256
    .line 257
    move-result-object v6

    .line 258
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 259
    .line 260
    .line 261
    move-result-object v10

    .line 262
    invoke-virtual {v10}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 263
    .line 264
    .line 265
    move-result-object v10

    .line 266
    const v11, 0x7f040059

    .line 267
    .line 268
    .line 269
    invoke-static {v6, v10, v11, v9}, Lslw;->c(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;IF)F

    .line 270
    .line 271
    .line 272
    move-result v6

    .line 273
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 274
    .line 275
    .line 276
    move-result-object v9

    .line 277
    invoke-virtual {v9}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 278
    .line 279
    .line 280
    move-result-object v9

    .line 281
    iget v9, v9, Landroid/util/DisplayMetrics;->density:F

    .line 282
    .line 283
    sub-float v10, v5, v6

    .line 284
    .line 285
    const/high16 v11, 0x40000000    # 2.0f

    .line 286
    .line 287
    div-float/2addr v10, v11

    .line 288
    div-float/2addr v10, v9

    .line 289
    invoke-static {v10}, Ljava/lang/Math;->round(F)I

    .line 290
    .line 291
    .line 292
    move-result v10

    .line 293
    const/4 v12, 0x2

    .line 294
    invoke-static {v12, v10}, Ljava/lang/Math;->max(II)I

    .line 295
    .line 296
    .line 297
    move-result v10

    .line 298
    const/16 v12, 0x8

    .line 299
    .line 300
    invoke-static {v12, v10}, Ljava/lang/Math;->min(II)I

    .line 301
    .line 302
    .line 303
    move-result v10

    .line 304
    packed-switch v10, :pswitch_data_0

    .line 305
    .line 306
    .line 307
    const v12, 0x7f080343

    .line 308
    .line 309
    .line 310
    goto :goto_2

    .line 311
    :pswitch_0
    const v12, 0x7f080342

    .line 312
    .line 313
    .line 314
    goto :goto_2

    .line 315
    :pswitch_1
    const v12, 0x7f080341

    .line 316
    .line 317
    .line 318
    goto :goto_2

    .line 319
    :pswitch_2
    const v12, 0x7f080340

    .line 320
    .line 321
    .line 322
    goto :goto_2

    .line 323
    :pswitch_3
    const v12, 0x7f08033f

    .line 324
    .line 325
    .line 326
    goto :goto_2

    .line 327
    :pswitch_4
    const v12, 0x7f08033e

    .line 328
    .line 329
    .line 330
    goto :goto_2

    .line 331
    :pswitch_5
    const v12, 0x7f08033d

    .line 332
    .line 333
    .line 334
    :goto_2
    int-to-float v13, v10

    .line 335
    mul-float/2addr v13, v9

    .line 336
    float-to-double v13, v13

    .line 337
    invoke-static {v13, v14}, Ljava/lang/Math;->floor(D)D

    .line 338
    .line 339
    .line 340
    move-result-wide v13

    .line 341
    double-to-int v13, v13

    .line 342
    sget-object v14, Lggh;->a:Lxhg;

    .line 343
    .line 344
    invoke-virtual {v14}, Lxgw;->b()Lxhu;

    .line 345
    .line 346
    .line 347
    move-result-object v14

    .line 348
    check-cast v14, Lxhd;

    .line 349
    .line 350
    const/16 v15, 0x4b

    .line 351
    .line 352
    move/from16 v16, v11

    .line 353
    .line 354
    const-string v11, "DeviceIntelligenceInlineSuggestionsRequest.java"

    .line 355
    .line 356
    const-string v3, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceInlineSuggestionsRequest"

    .line 357
    .line 358
    const-string v4, "<init>"

    .line 359
    .line 360
    invoke-interface {v14, v3, v4, v15, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 361
    .line 362
    .line 363
    move-result-object v3

    .line 364
    move-object/from16 v17, v3

    .line 365
    .line 366
    check-cast v17, Lxhd;

    .line 367
    .line 368
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 369
    .line 370
    .line 371
    move-result-object v19

    .line 372
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 373
    .line 374
    .line 375
    move-result-object v20

    .line 376
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 377
    .line 378
    .line 379
    move-result-object v21

    .line 380
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 381
    .line 382
    .line 383
    move-result-object v22

    .line 384
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 385
    .line 386
    .line 387
    move-result-object v23

    .line 388
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 389
    .line 390
    .line 391
    move-result-object v3

    .line 392
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 393
    .line 394
    .line 395
    move-result-object v4

    .line 396
    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 397
    .line 398
    .line 399
    move-result-object v4

    .line 400
    invoke-static {v3, v4, v8, v7}, Lslw;->h(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;II)I

    .line 401
    .line 402
    .line 403
    move-result v3

    .line 404
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 405
    .line 406
    .line 407
    move-result-object v24

    .line 408
    invoke-static/range {p1 .. p1}, Lggh;->c(Landroid/content/Context;)Landroid/util/Size;

    .line 409
    .line 410
    .line 411
    move-result-object v25

    .line 412
    invoke-static/range {p1 .. p1}, Lggh;->b(Landroid/content/Context;)Landroid/util/Size;

    .line 413
    .line 414
    .line 415
    move-result-object v26

    .line 416
    const-string v18, "DI Request: headerHeight=%f, chipHeight=%f, density=%f, paddingDp=%d, chipInsetVertical=%d, KeyboardHeaderHeightPx=%d, minSize=%s, maxSize=%s"

    .line 417
    .line 418
    invoke-interface/range {v17 .. v26}, Lxhd;->T(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 419
    .line 420
    .line 421
    iget-object v0, v0, Lgge;->m:Landroid/graphics/Rect;

    .line 422
    .line 423
    invoke-virtual {v0, v2, v13, v2, v13}, Landroid/graphics/Rect;->set(IIII)V

    .line 424
    .line 425
    .line 426
    new-instance v0, Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;

    .line 427
    .line 428
    new-instance v2, Ljava/util/ArrayList;

    .line 429
    .line 430
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 431
    .line 432
    .line 433
    invoke-direct {v0, v2}, Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;-><init>(Ljava/util/List;)V

    .line 434
    .line 435
    .line 436
    new-instance v2, Landroid/widget/inline/InlinePresentationSpec$Builder;

    .line 437
    .line 438
    invoke-static/range {p1 .. p1}, Lggh;->c(Landroid/content/Context;)Landroid/util/Size;

    .line 439
    .line 440
    .line 441
    move-result-object v3

    .line 442
    invoke-static/range {p1 .. p1}, Lggh;->b(Landroid/content/Context;)Landroid/util/Size;

    .line 443
    .line 444
    .line 445
    move-result-object v4

    .line 446
    invoke-direct {v2, v3, v4}, Landroid/widget/inline/InlinePresentationSpec$Builder;-><init>(Landroid/util/Size;Landroid/util/Size;)V

    .line 447
    .line 448
    .line 449
    sget-object v3, Loq;->a:Ljava/util/Set;

    .line 450
    .line 451
    new-instance v3, Ljava/util/ArrayList;

    .line 452
    .line 453
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 454
    .line 455
    .line 456
    invoke-static/range {p1 .. p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 457
    .line 458
    .line 459
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 460
    .line 461
    .line 462
    move-result-object v4

    .line 463
    const-class v5, Lphf;

    .line 464
    .line 465
    invoke-virtual {v4, v5}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 466
    .line 467
    .line 468
    move-result-object v4

    .line 469
    check-cast v4, Lphf;

    .line 470
    .line 471
    if-eqz v4, :cond_6

    .line 472
    .line 473
    iget-object v4, v4, Lphf;->a:Lpho;

    .line 474
    .line 475
    goto :goto_3

    .line 476
    :cond_6
    const/4 v4, 0x0

    .line 477
    :goto_3
    const/4 v5, 0x1

    .line 478
    if-eqz v4, :cond_7

    .line 479
    .line 480
    invoke-interface {v4}, Lpho;->v()Z

    .line 481
    .line 482
    .line 483
    move-result v4

    .line 484
    if-eqz v4, :cond_7

    .line 485
    .line 486
    move v4, v5

    .line 487
    goto :goto_4

    .line 488
    :cond_7
    move v4, v7

    .line 489
    :goto_4
    new-instance v6, Llhc;

    .line 490
    .line 491
    const-string v8, "style_v1"

    .line 492
    .line 493
    invoke-direct {v6, v8}, Llhc;-><init>(Ljava/lang/String;)V

    .line 494
    .line 495
    .line 496
    iget-object v6, v6, Llhc;->a:Ljava/lang/Object;

    .line 497
    .line 498
    check-cast v6, Landroid/os/Bundle;

    .line 499
    .line 500
    const-string v8, "layout_direction"

    .line 501
    .line 502
    invoke-virtual {v6, v8, v4}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 503
    .line 504
    .line 505
    if-nez v4, :cond_8

    .line 506
    .line 507
    const-string v4, "layout_truncation_preference"

    .line 508
    .line 509
    invoke-virtual {v6, v4, v5}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 510
    .line 511
    .line 512
    :cond_8
    invoke-static/range {p1 .. p1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 513
    .line 514
    .line 515
    move-result-object v4

    .line 516
    const-string v8, ".keyboard-device-intelligence-action-icon"

    .line 517
    .line 518
    const/high16 v9, -0x1000000

    .line 519
    .line 520
    invoke-interface {v4, v8, v9}, Lnin;->e(Ljava/lang/String;I)Landroid/content/res/ColorStateList;

    .line 521
    .line 522
    .line 523
    move-result-object v4

    .line 524
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 525
    .line 526
    .line 527
    move-result-object v8

    .line 528
    const v10, 0x7f070844

    .line 529
    .line 530
    .line 531
    invoke-virtual {v8, v10}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 532
    .line 533
    .line 534
    move-result v10

    .line 535
    const v11, 0x7f070843

    .line 536
    .line 537
    .line 538
    invoke-virtual {v8, v11}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 539
    .line 540
    .line 541
    move-result v8

    .line 542
    new-instance v17, Llhc;

    .line 543
    .line 544
    const/16 v21, 0x0

    .line 545
    .line 546
    const/16 v22, 0x0

    .line 547
    .line 548
    const/16 v18, 0x0

    .line 549
    .line 550
    const/16 v19, 0x0

    .line 551
    .line 552
    const/16 v20, 0x0

    .line 553
    .line 554
    invoke-direct/range {v17 .. v22}, Llhc;-><init>([C[B[B[B[B)V

    .line 555
    .line 556
    .line 557
    move-object/from16 v11, v17

    .line 558
    .line 559
    iget-object v13, v11, Llhc;->a:Ljava/lang/Object;

    .line 560
    .line 561
    check-cast v13, Landroid/os/Bundle;

    .line 562
    .line 563
    const-string v14, "background_color"

    .line 564
    .line 565
    invoke-virtual {v13, v14, v7}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 566
    .line 567
    .line 568
    invoke-virtual {v11, v7, v7}, Llhc;->K(II)V

    .line 569
    .line 570
    .line 571
    invoke-virtual {v11, v7, v7}, Llhc;->J(II)V

    .line 572
    .line 573
    .line 574
    invoke-virtual {v11}, Llhc;->I()Lou;

    .line 575
    .line 576
    .line 577
    move-result-object v11

    .line 578
    invoke-virtual {v11}, Lor;->d()V

    .line 579
    .line 580
    .line 581
    iget-object v11, v11, Lor;->a:Landroid/os/Bundle;

    .line 582
    .line 583
    const-string v13, "single_icon_chip_style"

    .line 584
    .line 585
    invoke-virtual {v6, v13, v11}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 586
    .line 587
    .line 588
    new-instance v11, Llhc;

    .line 589
    .line 590
    const/4 v13, 0x0

    .line 591
    invoke-direct {v11, v13, v13, v13, v13}, Llhc;-><init>([C[B[B[B)V

    .line 592
    .line 593
    .line 594
    invoke-virtual {v11, v10}, Llhc;->C(I)V

    .line 595
    .line 596
    .line 597
    invoke-virtual {v11, v10}, Llhc;->B(I)V

    .line 598
    .line 599
    .line 600
    sget-object v10, Landroid/widget/ImageView$ScaleType;->FIT_CENTER:Landroid/widget/ImageView$ScaleType;

    .line 601
    .line 602
    if-eqz v10, :cond_13

    .line 603
    .line 604
    iget-object v13, v11, Llhc;->a:Ljava/lang/Object;

    .line 605
    .line 606
    invoke-virtual {v10}, Landroid/widget/ImageView$ScaleType;->name()Ljava/lang/String;

    .line 607
    .line 608
    .line 609
    move-result-object v10

    .line 610
    check-cast v13, Landroid/os/Bundle;

    .line 611
    .line 612
    const-string v14, "image_scale_type"

    .line 613
    .line 614
    invoke-virtual {v13, v14, v10}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 615
    .line 616
    .line 617
    invoke-virtual {v11, v7, v8}, Llhc;->J(II)V

    .line 618
    .line 619
    .line 620
    invoke-virtual {v11, v4}, Llhc;->D(Landroid/content/res/ColorStateList;)V

    .line 621
    .line 622
    .line 623
    invoke-virtual {v11}, Llhc;->A()Los;

    .line 624
    .line 625
    .line 626
    move-result-object v4

    .line 627
    invoke-virtual {v4}, Lor;->d()V

    .line 628
    .line 629
    .line 630
    iget-object v4, v4, Lor;->a:Landroid/os/Bundle;

    .line 631
    .line 632
    const-string v8, "single_icon_chip_icon_style"

    .line 633
    .line 634
    invoke-virtual {v6, v8, v4}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 635
    .line 636
    .line 637
    invoke-static/range {p1 .. p1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 638
    .line 639
    .line 640
    move-result-object v4

    .line 641
    const-string v8, ".chip-item-suggestion-text"

    .line 642
    .line 643
    invoke-interface {v4, v8, v9}, Lnin;->e(Ljava/lang/String;I)Landroid/content/res/ColorStateList;

    .line 644
    .line 645
    .line 646
    move-result-object v8

    .line 647
    const-string v10, ".chip-item-suggestion-text-secondary"

    .line 648
    .line 649
    invoke-interface {v4, v10, v9}, Lnin;->e(Ljava/lang/String;I)Landroid/content/res/ColorStateList;

    .line 650
    .line 651
    .line 652
    move-result-object v4

    .line 653
    move-object/from16 v9, p1

    .line 654
    .line 655
    invoke-static {v9, v12}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 656
    .line 657
    .line 658
    move-result-object v10

    .line 659
    invoke-static {v9}, Lggh;->a(Landroid/content/Context;)Landroid/content/res/ColorStateList;

    .line 660
    .line 661
    .line 662
    move-result-object v11

    .line 663
    invoke-virtual {v11, v5}, Landroid/content/res/ColorStateList;->withAlpha(I)Landroid/content/res/ColorStateList;

    .line 664
    .line 665
    .line 666
    move-result-object v11

    .line 667
    invoke-virtual {v10, v11}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 668
    .line 669
    .line 670
    move-result-object v10

    .line 671
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m$1()Landroid/graphics/BlendMode;

    .line 672
    .line 673
    .line 674
    move-result-object v11

    .line 675
    invoke-static {v10, v11}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/drawable/Icon;Landroid/graphics/BlendMode;)Landroid/graphics/drawable/Icon;

    .line 676
    .line 677
    .line 678
    move-result-object v10

    .line 679
    invoke-virtual {v9}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 680
    .line 681
    .line 682
    move-result-object v11

    .line 683
    const v12, 0x7f070933

    .line 684
    .line 685
    .line 686
    invoke-virtual {v11, v12}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 687
    .line 688
    .line 689
    move-result v12

    .line 690
    invoke-static {v9}, Lqou;->b(Landroid/content/Context;)Lqot;

    .line 691
    .line 692
    .line 693
    move-result-object v13

    .line 694
    const/high16 v14, 0x41600000    # 14.0f

    .line 695
    .line 696
    if-eqz v13, :cond_9

    .line 697
    .line 698
    invoke-virtual {v13, v14}, Lqot;->b(F)F

    .line 699
    .line 700
    .line 701
    move-result v14

    .line 702
    :cond_9
    invoke-virtual {v9}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 703
    .line 704
    .line 705
    move-result-object v13

    .line 706
    invoke-virtual {v13}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 707
    .line 708
    .line 709
    move-result-object v13

    .line 710
    invoke-static {v5, v14, v13}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 711
    .line 712
    .line 713
    move-result v5

    .line 714
    const v13, 0x7f07092f

    .line 715
    .line 716
    .line 717
    invoke-virtual {v11, v13}, Landroid/content/res/Resources;->getDimension(I)F

    .line 718
    .line 719
    .line 720
    move-result v13

    .line 721
    div-float v13, v13, v16

    .line 722
    .line 723
    invoke-static {v13}, Ljava/lang/Math;->round(F)I

    .line 724
    .line 725
    .line 726
    move-result v13

    .line 727
    const v14, 0x7f070930

    .line 728
    .line 729
    .line 730
    invoke-virtual {v11, v14}, Landroid/content/res/Resources;->getDimension(I)F

    .line 731
    .line 732
    .line 733
    move-result v14

    .line 734
    const v15, 0x7f070932

    .line 735
    .line 736
    .line 737
    invoke-virtual {v11, v15}, Landroid/content/res/Resources;->getDimension(I)F

    .line 738
    .line 739
    .line 740
    move-result v15

    .line 741
    add-float/2addr v14, v15

    .line 742
    int-to-float v15, v13

    .line 743
    sub-float/2addr v14, v15

    .line 744
    invoke-static {v14}, Ljava/lang/Math;->round(F)I

    .line 745
    .line 746
    .line 747
    move-result v14

    .line 748
    const v15, 0x7f070938

    .line 749
    .line 750
    .line 751
    invoke-virtual {v11, v15}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 752
    .line 753
    .line 754
    move-result v11

    .line 755
    new-instance v17, Llhc;

    .line 756
    .line 757
    const/16 v21, 0x0

    .line 758
    .line 759
    const/16 v22, 0x0

    .line 760
    .line 761
    const/16 v18, 0x0

    .line 762
    .line 763
    const/16 v19, 0x0

    .line 764
    .line 765
    const/16 v20, 0x0

    .line 766
    .line 767
    invoke-direct/range {v17 .. v22}, Llhc;-><init>([C[B[B[B[B)V

    .line 768
    .line 769
    .line 770
    move-object/from16 v15, v17

    .line 771
    .line 772
    invoke-virtual {v15, v14, v14}, Llhc;->K(II)V

    .line 773
    .line 774
    .line 775
    if-eqz v10, :cond_12

    .line 776
    .line 777
    iget-object v14, v15, Llhc;->a:Ljava/lang/Object;

    .line 778
    .line 779
    check-cast v14, Landroid/os/Bundle;

    .line 780
    .line 781
    const-string v7, "background"

    .line 782
    .line 783
    invoke-virtual {v14, v7, v10}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 784
    .line 785
    .line 786
    invoke-virtual {v15}, Llhc;->I()Lou;

    .line 787
    .line 788
    .line 789
    move-result-object v7

    .line 790
    invoke-virtual {v7}, Lor;->d()V

    .line 791
    .line 792
    .line 793
    iget-object v7, v7, Lor;->a:Landroid/os/Bundle;

    .line 794
    .line 795
    const-string v10, "chip_style"

    .line 796
    .line 797
    invoke-virtual {v6, v10, v7}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 798
    .line 799
    .line 800
    new-instance v7, Llhc;

    .line 801
    .line 802
    const/4 v10, 0x0

    .line 803
    invoke-direct {v7, v10, v10, v10, v10}, Llhc;-><init>([C[B[B[B)V

    .line 804
    .line 805
    .line 806
    invoke-virtual {v7, v12}, Llhc;->C(I)V

    .line 807
    .line 808
    .line 809
    invoke-virtual {v7, v12}, Llhc;->B(I)V

    .line 810
    .line 811
    .line 812
    invoke-virtual {v7, v8}, Llhc;->D(Landroid/content/res/ColorStateList;)V

    .line 813
    .line 814
    .line 815
    invoke-virtual {v7, v13, v13}, Llhc;->J(II)V

    .line 816
    .line 817
    .line 818
    invoke-virtual {v7}, Llhc;->A()Los;

    .line 819
    .line 820
    .line 821
    move-result-object v7

    .line 822
    invoke-virtual {v7}, Lor;->d()V

    .line 823
    .line 824
    .line 825
    iget-object v7, v7, Lor;->a:Landroid/os/Bundle;

    .line 826
    .line 827
    const-string v10, "start_icon_style"

    .line 828
    .line 829
    invoke-virtual {v6, v10, v7}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 830
    .line 831
    .line 832
    new-instance v17, Llhc;

    .line 833
    .line 834
    const/16 v21, 0x0

    .line 835
    .line 836
    const/16 v22, 0x0

    .line 837
    .line 838
    const/16 v18, 0x0

    .line 839
    .line 840
    const/16 v19, 0x0

    .line 841
    .line 842
    const/16 v20, 0x0

    .line 843
    .line 844
    invoke-direct/range {v17 .. v22}, Llhc;-><init>([B[B[B[B[B)V

    .line 845
    .line 846
    .line 847
    move-object/from16 v7, v17

    .line 848
    .line 849
    invoke-virtual {v8}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 850
    .line 851
    .line 852
    move-result v10

    .line 853
    invoke-virtual {v7, v10}, Llhc;->F(I)V

    .line 854
    .line 855
    .line 856
    invoke-virtual {v7, v5}, Llhc;->G(F)V

    .line 857
    .line 858
    .line 859
    invoke-virtual {v7}, Llhc;->H()V

    .line 860
    .line 861
    .line 862
    sub-int v10, v13, v11

    .line 863
    .line 864
    invoke-virtual {v7, v10, v10}, Llhc;->K(II)V

    .line 865
    .line 866
    .line 867
    invoke-virtual {v7}, Llhc;->E()Lot;

    .line 868
    .line 869
    .line 870
    move-result-object v7

    .line 871
    invoke-virtual {v7}, Lor;->d()V

    .line 872
    .line 873
    .line 874
    iget-object v7, v7, Lor;->a:Landroid/os/Bundle;

    .line 875
    .line 876
    const-string v11, "title_style"

    .line 877
    .line 878
    invoke-virtual {v6, v11, v7}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 879
    .line 880
    .line 881
    new-instance v17, Llhc;

    .line 882
    .line 883
    invoke-direct/range {v17 .. v22}, Llhc;-><init>([B[B[B[B[B)V

    .line 884
    .line 885
    .line 886
    move-object/from16 v7, v17

    .line 887
    .line 888
    invoke-virtual {v4}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 889
    .line 890
    .line 891
    move-result v4

    .line 892
    invoke-virtual {v7, v4}, Llhc;->F(I)V

    .line 893
    .line 894
    .line 895
    invoke-virtual {v7, v5}, Llhc;->G(F)V

    .line 896
    .line 897
    .line 898
    invoke-virtual {v7}, Llhc;->H()V

    .line 899
    .line 900
    .line 901
    invoke-virtual {v7, v13, v10}, Llhc;->K(II)V

    .line 902
    .line 903
    .line 904
    invoke-virtual {v7}, Llhc;->E()Lot;

    .line 905
    .line 906
    .line 907
    move-result-object v4

    .line 908
    invoke-virtual {v4}, Lor;->d()V

    .line 909
    .line 910
    .line 911
    iget-object v4, v4, Lor;->a:Landroid/os/Bundle;

    .line 912
    .line 913
    const-string v5, "subtitle_style"

    .line 914
    .line 915
    invoke-virtual {v6, v5, v4}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 916
    .line 917
    .line 918
    new-instance v4, Llhc;

    .line 919
    .line 920
    const/4 v10, 0x0

    .line 921
    invoke-direct {v4, v10, v10, v10, v10}, Llhc;-><init>([C[B[B[B)V

    .line 922
    .line 923
    .line 924
    invoke-virtual {v4, v12}, Llhc;->C(I)V

    .line 925
    .line 926
    .line 927
    invoke-virtual {v4, v12}, Llhc;->B(I)V

    .line 928
    .line 929
    .line 930
    invoke-virtual {v4, v8}, Llhc;->D(Landroid/content/res/ColorStateList;)V

    .line 931
    .line 932
    .line 933
    invoke-virtual {v4, v13, v13}, Llhc;->J(II)V

    .line 934
    .line 935
    .line 936
    invoke-virtual {v4}, Llhc;->A()Los;

    .line 937
    .line 938
    .line 939
    move-result-object v4

    .line 940
    invoke-virtual {v4}, Lor;->d()V

    .line 941
    .line 942
    .line 943
    iget-object v4, v4, Lor;->a:Landroid/os/Bundle;

    .line 944
    .line 945
    const-string v5, "end_icon_style"

    .line 946
    .line 947
    invoke-virtual {v6, v5, v4}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 948
    .line 949
    .line 950
    new-instance v4, Lov;

    .line 951
    .line 952
    invoke-direct {v4, v6}, Lov;-><init>(Landroid/os/Bundle;)V

    .line 953
    .line 954
    .line 955
    sget-object v5, Loq;->a:Ljava/util/Set;

    .line 956
    .line 957
    const-string v6, "androidx.autofill.inline.ui.version:v1"

    .line 958
    .line 959
    invoke-interface {v5, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 960
    .line 961
    .line 962
    move-result v5

    .line 963
    if-eqz v5, :cond_11

    .line 964
    .line 965
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 966
    .line 967
    .line 968
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 969
    .line 970
    .line 971
    move-result v4

    .line 972
    if-nez v4, :cond_10

    .line 973
    .line 974
    new-instance v4, Landroid/os/Bundle;

    .line 975
    .line 976
    invoke-direct {v4}, Landroid/os/Bundle;-><init>()V

    .line 977
    .line 978
    .line 979
    new-instance v5, Ljava/util/ArrayList;

    .line 980
    .line 981
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 982
    .line 983
    .line 984
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 985
    .line 986
    .line 987
    move-result-object v3

    .line 988
    :goto_5
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 989
    .line 990
    .line 991
    move-result v6

    .line 992
    if-eqz v6, :cond_a

    .line 993
    .line 994
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 995
    .line 996
    .line 997
    move-result-object v6

    .line 998
    check-cast v6, Lop;

    .line 999
    .line 1000
    invoke-interface {v6}, Lop;->b()Ljava/lang/String;

    .line 1001
    .line 1002
    .line 1003
    move-result-object v7

    .line 1004
    invoke-interface {v6}, Lop;->b()Ljava/lang/String;

    .line 1005
    .line 1006
    .line 1007
    move-result-object v8

    .line 1008
    invoke-virtual {v5, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 1009
    .line 1010
    .line 1011
    invoke-interface {v6}, Lop;->a()Landroid/os/Bundle;

    .line 1012
    .line 1013
    .line 1014
    move-result-object v6

    .line 1015
    invoke-virtual {v4, v7, v6}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 1016
    .line 1017
    .line 1018
    goto :goto_5

    .line 1019
    :cond_a
    const-string v3, "androidx.autofill.inline.ui.version:key"

    .line 1020
    .line 1021
    invoke-virtual {v4, v3, v5}, Landroid/os/Bundle;->putStringArrayList(Ljava/lang/String;Ljava/util/ArrayList;)V

    .line 1022
    .line 1023
    .line 1024
    invoke-static {v2, v4}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/inline/InlinePresentationSpec$Builder;Landroid/os/Bundle;)Landroid/widget/inline/InlinePresentationSpec$Builder;

    .line 1025
    .line 1026
    .line 1027
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/inline/InlinePresentationSpec$Builder;)Landroid/widget/inline/InlinePresentationSpec;

    .line 1028
    .line 1029
    .line 1030
    move-result-object v2

    .line 1031
    const/4 v3, 0x0

    .line 1032
    :goto_6
    const/16 v4, 0x9

    .line 1033
    .line 1034
    if-ge v3, v4, :cond_b

    .line 1035
    .line 1036
    invoke-static {v0, v2}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;Landroid/widget/inline/InlinePresentationSpec;)Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;

    .line 1037
    .line 1038
    .line 1039
    add-int/lit8 v3, v3, 0x1

    .line 1040
    .line 1041
    goto :goto_6

    .line 1042
    :cond_b
    invoke-static {v0, v4}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;I)Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;

    .line 1043
    .line 1044
    .line 1045
    invoke-static {v9}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 1046
    .line 1047
    .line 1048
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v2

    .line 1052
    const-class v3, Lphf;

    .line 1053
    .line 1054
    invoke-virtual {v2, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v2

    .line 1058
    check-cast v2, Lphf;

    .line 1059
    .line 1060
    if-eqz v2, :cond_c

    .line 1061
    .line 1062
    iget-object v4, v2, Lphf;->a:Lpho;

    .line 1063
    .line 1064
    goto :goto_7

    .line 1065
    :cond_c
    move-object v4, v10

    .line 1066
    :goto_7
    if-nez v4, :cond_d

    .line 1067
    .line 1068
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/os/LocaleList;

    .line 1069
    .line 1070
    .line 1071
    move-result-object v2

    .line 1072
    const/4 v4, 0x0

    .line 1073
    goto :goto_9

    .line 1074
    :cond_d
    invoke-interface {v4}, Lpho;->i()Lskw;

    .line 1075
    .line 1076
    .line 1077
    move-result-object v2

    .line 1078
    invoke-virtual {v2}, Lskw;->t()Ljava/util/Locale;

    .line 1079
    .line 1080
    .line 1081
    move-result-object v2

    .line 1082
    new-instance v3, Lwys;

    .line 1083
    .line 1084
    const/4 v5, 0x4

    .line 1085
    invoke-direct {v3, v5}, Lwym;-><init>(I)V

    .line 1086
    .line 1087
    .line 1088
    invoke-virtual {v3, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 1089
    .line 1090
    .line 1091
    invoke-interface {v4}, Lpho;->j()Lxaf;

    .line 1092
    .line 1093
    .line 1094
    move-result-object v4

    .line 1095
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 1096
    .line 1097
    .line 1098
    move-result-object v4

    .line 1099
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1100
    .line 1101
    .line 1102
    move-result v5

    .line 1103
    if-eqz v5, :cond_f

    .line 1104
    .line 1105
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v5

    .line 1109
    check-cast v5, Lskw;

    .line 1110
    .line 1111
    invoke-virtual {v5}, Lskw;->t()Ljava/util/Locale;

    .line 1112
    .line 1113
    .line 1114
    move-result-object v5

    .line 1115
    invoke-virtual {v2, v5}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 1116
    .line 1117
    .line 1118
    move-result v6

    .line 1119
    if-nez v6, :cond_e

    .line 1120
    .line 1121
    invoke-virtual {v3, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 1122
    .line 1123
    .line 1124
    :cond_e
    goto :goto_8

    .line 1125
    :cond_f
    new-instance v2, Landroid/os/LocaleList;

    .line 1126
    .line 1127
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 1128
    .line 1129
    .line 1130
    move-result-object v3

    .line 1131
    const/4 v4, 0x0

    .line 1132
    new-array v5, v4, [Ljava/util/Locale;

    .line 1133
    .line 1134
    invoke-virtual {v3, v5}, Lwyn;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 1135
    .line 1136
    .line 1137
    move-result-object v3

    .line 1138
    check-cast v3, [Ljava/util/Locale;

    .line 1139
    .line 1140
    invoke-direct {v2, v3}, Landroid/os/LocaleList;-><init>([Ljava/util/Locale;)V

    .line 1141
    .line 1142
    .line 1143
    :goto_9
    invoke-static {v0, v2}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;Landroid/os/LocaleList;)Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;

    .line 1144
    .line 1145
    .line 1146
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionsRequest$Builder;)Landroid/view/inputmethod/InlineSuggestionsRequest;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v0

    .line 1150
    sget-object v2, Lggk;->a:Lggk;

    .line 1151
    .line 1152
    new-array v3, v4, [Ljava/lang/Object;

    .line 1153
    .line 1154
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1155
    .line 1156
    .line 1157
    move-object v4, v0

    .line 1158
    goto :goto_a

    .line 1159
    :cond_10
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1160
    .line 1161
    const-string v1, "Please put at least one style in the builder"

    .line 1162
    .line 1163
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1164
    .line 1165
    .line 1166
    throw v0

    .line 1167
    :cond_11
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1168
    .line 1169
    const-string v1, "Unsupported style version: androidx.autofill.inline.ui.version:v1"

    .line 1170
    .line 1171
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1172
    .line 1173
    .line 1174
    throw v0

    .line 1175
    :cond_12
    new-instance v0, Ljava/lang/NullPointerException;

    .line 1176
    .line 1177
    const-string v1, "background icon should not be null"

    .line 1178
    .line 1179
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 1180
    .line 1181
    .line 1182
    throw v0

    .line 1183
    :cond_13
    new-instance v0, Ljava/lang/NullPointerException;

    .line 1184
    .line 1185
    const-string v1, "scaleType should not be null"

    .line 1186
    .line 1187
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 1188
    .line 1189
    .line 1190
    throw v0

    .line 1191
    :cond_14
    const/4 v10, 0x0

    .line 1192
    sget-object v0, Lgge;->a:Lxhg;

    .line 1193
    .line 1194
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1195
    .line 1196
    .line 1197
    move-result-object v0

    .line 1198
    check-cast v0, Lxhd;

    .line 1199
    .line 1200
    const/16 v1, 0xe1

    .line 1201
    .line 1202
    invoke-interface {v0, v3, v2, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1203
    .line 1204
    .line 1205
    move-result-object v0

    .line 1206
    check-cast v0, Lxhd;

    .line 1207
    .line 1208
    const-string v1, "Inline suggestions disabled since talkback is on"

    .line 1209
    .line 1210
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1211
    .line 1212
    .line 1213
    move-object v4, v10

    .line 1214
    :goto_a
    return-object v4

    .line 1215
    :pswitch_data_0
    .packed-switch 0x2
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 4

    .line 1
    iput-boolean p3, p0, Lgge;->n:Z

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const v2, 0x7f140a87

    .line 12
    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    invoke-virtual {v1, v2, v3}, Lcgm;->x(IZ)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_1

    .line 20
    .line 21
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    const-class v2, Lmtq;

    .line 26
    .line 27
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lmtq;

    .line 32
    .line 33
    if-nez v1, :cond_0

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    :goto_0
    invoke-static {v1}, Lmtq;->z(Lmsa;)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-nez v1, :cond_2

    .line 46
    .line 47
    :cond_1
    invoke-static {v0}, Lpjh;->am(Landroid/content/Context;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_2

    .line 52
    .line 53
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 54
    .line 55
    .line 56
    const/4 v3, 0x1

    .line 57
    :cond_2
    return v3
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "DeviceIntelligenceExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final hp()V
    .locals 1

    .line 1
    iget v0, p0, Lgge;->f:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lgge;->f:I

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-boolean v0, p0, Lgge;->n:Z

    .line 9
    .line 10
    invoke-direct {p0}, Lgge;->E()V

    .line 11
    .line 12
    .line 13
    invoke-super {p0}, Lojv;->hp()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final if()V
    .locals 4

    .line 1
    iget-object v0, p0, Lgge;->p:Lpgl;

    .line 2
    .line 3
    sget-object v1, Lyav;->a:Lyav;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 6
    .line 7
    .line 8
    new-instance v0, Lggv;

    .line 9
    .line 10
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-direct {v0, v1}, Lggv;-><init>(Loki;)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lgge;->h:Lggv;

    .line 18
    .line 19
    new-instance v0, Lggi;

    .line 20
    .line 21
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    iget-object v2, p0, Lgge;->k:Lqhs;

    .line 26
    .line 27
    invoke-direct {v0, v1, v2}, Lggi;-><init>(Landroid/content/Context;Lqhs;)V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lgge;->l:Lggi;

    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    new-array v2, v1, [Ljava/lang/Object;

    .line 34
    .line 35
    const/4 v3, 0x0

    .line 36
    aput-object v0, v2, v3

    .line 37
    .line 38
    invoke-static {v2, v1}, Lxku;->y([Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    new-instance v0, Lxed;

    .line 42
    .line 43
    invoke-direct {v0, v2, v1}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lgge;->b:Lqhw;

    .line 47
    .line 48
    invoke-interface {p0, v0}, Lqhw;->b(Ljava/util/Collection;)Lqhw;

    .line 49
    .line 50
    .line 51
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 8
    .line 9
    iput-boolean p2, p0, Lgge;->n:Z

    .line 10
    .line 11
    iget p2, p0, Lgge;->f:I

    .line 12
    .line 13
    add-int/lit8 p2, p2, 0x1

    .line 14
    .line 15
    iput p2, p0, Lgge;->f:I

    .line 16
    .line 17
    invoke-static {p1}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    iget-boolean p1, p0, Lgge;->n:Z

    .line 21
    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    invoke-direct {p0}, Lgge;->E()V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lgge;->d:Lrbk;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    iget p1, p1, Lqey;->c:I

    .line 18
    .line 19
    const/16 v1, -0x272c

    .line 20
    .line 21
    if-ne p1, v1, :cond_0

    .line 22
    .line 23
    iget-object p1, p0, Lgge;->o:Lpvy;

    .line 24
    .line 25
    if-eqz p1, :cond_0

    .line 26
    .line 27
    sget-object v1, Lpvy;->c:Lpvy;

    .line 28
    .line 29
    if-ne p1, v1, :cond_0

    .line 30
    .line 31
    iget-object p1, v0, Lrbk;->d:Lrbl;

    .line 32
    .line 33
    const/4 v0, 0x1

    .line 34
    invoke-static {p1, v0}, Lrbf;->c(Lrbl;Z)V

    .line 35
    .line 36
    .line 37
    const/4 p1, 0x0

    .line 38
    iput-object p1, p0, Lgge;->d:Lrbk;

    .line 39
    .line 40
    iput-object p1, p0, Lgge;->o:Lpvy;

    .line 41
    .line 42
    :cond_0
    const/4 p0, 0x0

    .line 43
    return p0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final v()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lgge;->w()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lgge;->e:Lgfu;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iput-object v1, v0, Lgfu;->g:Ljava/lang/Runnable;

    .line 10
    .line 11
    iget-object v2, v0, Lgfu;->i:Lwyx;

    .line 12
    .line 13
    new-instance v3, Lffk;

    .line 14
    .line 15
    const/4 v4, 0x7

    .line 16
    invoke-direct {v3, v4}, Lffk;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-static {v2, v3}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 20
    .line 21
    .line 22
    iget-object v0, v0, Lgfu;->j:Lwyx;

    .line 23
    .line 24
    new-instance v2, Lffk;

    .line 25
    .line 26
    const/16 v3, 0x8

    .line 27
    .line 28
    invoke-direct {v2, v3}, Lffk;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0, v2}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 32
    .line 33
    .line 34
    iput-object v1, p0, Lgge;->e:Lgfu;

    .line 35
    .line 36
    :cond_0
    iget-object v0, p0, Lgge;->d:Lrbk;

    .line 37
    .line 38
    if-eqz v0, :cond_1

    .line 39
    .line 40
    iget-object v0, v0, Lrbk;->d:Lrbl;

    .line 41
    .line 42
    invoke-static {v0}, Lrbf;->a(Lrbl;)V

    .line 43
    .line 44
    .line 45
    iput-object v1, p0, Lgge;->d:Lrbk;

    .line 46
    .line 47
    iput-object v1, p0, Lgge;->o:Lpvy;

    .line 48
    .line 49
    :cond_1
    return-void
.end method

.method public final w()V
    .locals 2

    .line 1
    iget-boolean p0, p0, Lgge;->c:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    const/4 v0, 0x1

    .line 7
    const-string v1, "device_intelligence_onboarding_banner"

    .line 8
    .line 9
    invoke-static {v1, p0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final x()V
    .locals 1

    .line 1
    iget-object p0, p0, Lgge;->h:Lggv;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-object v0, p0, Lggv;->e:Landroid/view/View;

    .line 7
    .line 8
    invoke-static {}, Lggv;->a()V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final y(ILjava/util/concurrent/atomic/AtomicInteger;[Landroid/view/View;Lrbj;Lrbl;Z)V
    .locals 8

    .line 1
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-nez p2, :cond_7

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    if-eqz p2, :cond_6

    .line 12
    .line 13
    iget p2, p0, Lgge;->f:I

    .line 14
    .line 15
    if-ne p1, p2, :cond_6

    .line 16
    .line 17
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object v7

    .line 21
    invoke-direct {p0}, Lgge;->F()Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eqz p1, :cond_7

    .line 26
    .line 27
    invoke-static {p3}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    new-instance p2, Lequ;

    .line 32
    .line 33
    const/16 p3, 0xb

    .line 34
    .line 35
    invoke-direct {p2, p3}, Lequ;-><init>(I)V

    .line 36
    .line 37
    .line 38
    invoke-interface {p1, p2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    sget-object p2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 43
    .line 44
    invoke-interface {p1, p2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Lwyx;

    .line 49
    .line 50
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    invoke-virtual {p2}, Loki;->j()Landroid/content/Context;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    new-instance p2, Lgfu;

    .line 59
    .line 60
    invoke-static {v3}, Lggh;->a(Landroid/content/Context;)Landroid/content/res/ColorStateList;

    .line 61
    .line 62
    .line 63
    move-result-object p3

    .line 64
    iget-object v0, p0, Lgge;->m:Landroid/graphics/Rect;

    .line 65
    .line 66
    invoke-direct {p2, p1, p3, v0, p5}, Lgfu;-><init>(Lwyx;Landroid/content/res/ColorStateList;Landroid/graphics/Rect;Lrbl;)V

    .line 67
    .line 68
    .line 69
    iput-object p2, p0, Lgge;->e:Lgfu;

    .line 70
    .line 71
    iget-object p3, p2, Lgfu;->c:Lwyx;

    .line 72
    .line 73
    new-instance v0, Lfts;

    .line 74
    .line 75
    const/4 v1, 0x4

    .line 76
    invoke-direct {v0, p2, v1}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    invoke-static {p3, v0}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 80
    .line 81
    .line 82
    iget-object p2, p0, Lgge;->d:Lrbk;

    .line 83
    .line 84
    if-nez p2, :cond_0

    .line 85
    .line 86
    const/4 p2, 0x1

    .line 87
    goto :goto_0

    .line 88
    :cond_0
    const/4 p2, 0x0

    .line 89
    :goto_0
    move v2, p2

    .line 90
    invoke-static {p5}, Lrbk;->b(Lrbl;)Z

    .line 91
    .line 92
    .line 93
    move-result v4

    .line 94
    invoke-static {p5}, Lrbk;->c(Lrbl;)Z

    .line 95
    .line 96
    .line 97
    move-result v5

    .line 98
    new-instance v0, Lgga;

    .line 99
    .line 100
    move-object v1, p0

    .line 101
    move-object v6, p5

    .line 102
    invoke-direct/range {v0 .. v7}, Lgga;-><init>(Lgge;ZLandroid/content/Context;ZZLrbl;Landroid/content/Context;)V

    .line 103
    .line 104
    .line 105
    iput-object v0, p4, Lrbj;->b:Lacxh;

    .line 106
    .line 107
    invoke-virtual {p4, p1}, Lrbj;->e(Ljava/util/List;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {p4}, Lrbj;->c()V

    .line 111
    .line 112
    .line 113
    new-instance p0, Ldlu;

    .line 114
    .line 115
    const/16 p2, 0x9

    .line 116
    .line 117
    invoke-direct {p0, v1, p2}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 118
    .line 119
    .line 120
    iput-object p0, p4, Lrbj;->d:Lacxh;

    .line 121
    .line 122
    invoke-virtual {p4}, Lrbj;->a()Lrbk;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    if-nez p6, :cond_1

    .line 127
    .line 128
    invoke-virtual {v1}, Lgge;->x()V

    .line 129
    .line 130
    .line 131
    :cond_1
    invoke-static {v6}, Lrbk;->a(Lrbl;)Z

    .line 132
    .line 133
    .line 134
    move-result p2

    .line 135
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 136
    .line 137
    .line 138
    move-result p1

    .line 139
    if-eqz p1, :cond_2

    .line 140
    .line 141
    invoke-virtual {v1}, Lgge;->v()V

    .line 142
    .line 143
    .line 144
    if-nez p2, :cond_7

    .line 145
    .line 146
    iget-object p0, p0, Lrbk;->f:Lacxh;

    .line 147
    .line 148
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    goto :goto_4

    .line 152
    :cond_2
    iget-object p1, v1, Lgge;->d:Lrbk;

    .line 153
    .line 154
    if-eqz p1, :cond_3

    .line 155
    .line 156
    iget-object p3, p0, Lrbk;->d:Lrbl;

    .line 157
    .line 158
    iget-object p1, p1, Lrbk;->d:Lrbl;

    .line 159
    .line 160
    if-eq p1, p3, :cond_3

    .line 161
    .line 162
    invoke-virtual {v1}, Lgge;->v()V

    .line 163
    .line 164
    .line 165
    :cond_3
    iput-object p0, v1, Lgge;->d:Lrbk;

    .line 166
    .line 167
    new-instance p1, Lrxm;

    .line 168
    .line 169
    const-string p3, "DI.displaySuggestions"

    .line 170
    .line 171
    invoke-direct {p1, p3}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    if-eqz p2, :cond_4

    .line 175
    .line 176
    :try_start_0
    sget-object p2, Lpvy;->a:Lpvy;

    .line 177
    .line 178
    goto :goto_1

    .line 179
    :cond_4
    sget-object p2, Lpvy;->c:Lpvy;

    .line 180
    .line 181
    :goto_1
    iput-object p2, v1, Lgge;->o:Lpvy;

    .line 182
    .line 183
    invoke-static {v3}, Lgge;->A(Landroid/content/Context;)Z

    .line 184
    .line 185
    .line 186
    move-result p2

    .line 187
    if-eqz p2, :cond_5

    .line 188
    .line 189
    new-instance p2, Ljava/util/EnumMap;

    .line 190
    .line 191
    const-class p3, Lqgi;

    .line 192
    .line 193
    invoke-direct {p2, p3}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 194
    .line 195
    .line 196
    sget-object p3, Lqgi;->c:Lqgi;

    .line 197
    .line 198
    invoke-interface {p2, p3, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    iget-object p0, v1, Lgge;->o:Lpvy;

    .line 202
    .line 203
    invoke-static {p2, p0}, Lrbg;->c(Ljava/util/Map;Lpvy;)V

    .line 204
    .line 205
    .line 206
    goto :goto_2

    .line 207
    :cond_5
    iget-object p2, v1, Lgge;->o:Lpvy;

    .line 208
    .line 209
    invoke-static {p0, p2}, Lrbg;->a(Lrbk;Lpvy;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 210
    .line 211
    .line 212
    :goto_2
    invoke-virtual {p1}, Lrxm;->close()V

    .line 213
    .line 214
    .line 215
    goto :goto_4

    .line 216
    :catchall_0
    move-exception v0

    .line 217
    move-object p0, v0

    .line 218
    :try_start_1
    invoke-virtual {p1}, Lrxm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 219
    .line 220
    .line 221
    goto :goto_3

    .line 222
    :catchall_1
    move-exception v0

    .line 223
    move-object p1, v0

    .line 224
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 225
    .line 226
    .line 227
    :goto_3
    throw p0

    .line 228
    :cond_6
    move-object v6, p5

    .line 229
    sget-object p0, Lgge;->a:Lxhg;

    .line 230
    .line 231
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    check-cast p0, Lxhd;

    .line 236
    .line 237
    const/16 p1, 0x25c

    .line 238
    .line 239
    const-string p2, "DeviceIntelligenceExtension.java"

    .line 240
    .line 241
    const-string p3, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 242
    .line 243
    const-string p4, "onInflationComplete"

    .line 244
    .line 245
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    check-cast p0, Lxhd;

    .line 250
    .line 251
    const-string p1, "Extension deactivated or generation changed; dropping suggestions for category %s"

    .line 252
    .line 253
    invoke-interface {p0, p1, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    :cond_7
    :goto_4
    return-void
.end method

.method public final z(Landroid/content/Context;Landroid/view/inputmethod/InlineSuggestionsResponse;)Z
    .locals 25

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    new-instance v11, Lrxm;

    .line 4
    .line 5
    const-string v0, "DI.onInlineSuggestionsResponse"

    .line 6
    .line 7
    invoke-direct {v11, v0}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    invoke-static/range {p2 .. p2}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionsResponse;)Ljava/util/List;

    .line 11
    .line 12
    .line 13
    move-result-object v12

    .line 14
    iget v0, v1, Lgge;->f:I

    .line 15
    .line 16
    const/4 v13, 0x1

    .line 17
    add-int/lit8 v2, v0, 0x1

    .line 18
    .line 19
    iput v2, v1, Lgge;->f:I

    .line 20
    .line 21
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 22
    .line 23
    .line 24
    move-result v14
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 25
    if-nez v14, :cond_0

    .line 26
    .line 27
    :try_start_1
    invoke-direct {v1}, Lgge;->E()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    .line 29
    .line 30
    goto/16 :goto_4

    .line 31
    .line 32
    :cond_0
    :try_start_2
    invoke-direct {v1}, Lgge;->F()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    const/4 v15, 0x0

    .line 37
    if-nez v0, :cond_1

    .line 38
    .line 39
    move-object/from16 v24, v11

    .line 40
    .line 41
    move v13, v15

    .line 42
    goto/16 :goto_5

    .line 43
    .line 44
    :cond_1
    invoke-interface {v12}, Ljava/util/List;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 48
    const-string v8, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 49
    .line 50
    const-string v9, "DeviceIntelligenceExtension.java"

    .line 51
    .line 52
    if-eqz v0, :cond_2

    .line 53
    .line 54
    :try_start_3
    sget-object v0, Lgge;->a:Lxhg;

    .line 55
    .line 56
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Lxhd;

    .line 61
    .line 62
    const-string v3, "getCategory"

    .line 63
    .line 64
    const/16 v4, 0x150

    .line 65
    .line 66
    invoke-interface {v0, v8, v3, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Lxhd;

    .line 71
    .line 72
    const-string v3, "Getting category from an empty list of InlineSuggestion."

    .line 73
    .line 74
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    sget-object v0, Lrbl;->a:Lrbl;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    :try_start_4
    invoke-interface {v12, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/inputmethod/InlineSuggestion;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestion;)Landroid/view/inputmethod/InlineSuggestionInfo;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    invoke-static {v0}, Lgge;->D(Landroid/view/inputmethod/InlineSuggestionInfo;)Lrbl;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    :goto_0
    move-object v6, v0

    .line 97
    invoke-static {}, Lgge;->u()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v10

    .line 101
    sget-object v0, Lgge;->i:Lomh;

    .line 102
    .line 103
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    check-cast v0, Ljava/lang/Boolean;

    .line 108
    .line 109
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 110
    .line 111
    .line 112
    move-result v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 113
    if-eqz v0, :cond_3

    .line 114
    .line 115
    :try_start_5
    sget-object v0, Lrbk;->c:Ljava/util/Set;

    .line 116
    .line 117
    invoke-interface {v0, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    if-eqz v0, :cond_3

    .line 122
    .line 123
    invoke-virtual {v1}, Lojv;->af()Landroid/content/Context;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    invoke-static {v0}, Lrme;->d(Landroid/content/Context;)Z

    .line 128
    .line 129
    .line 130
    move-result v0

    .line 131
    if-eqz v0, :cond_3

    .line 132
    .line 133
    invoke-static {v10}, Lrme;->a(Ljava/lang/String;)Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-eqz v0, :cond_3

    .line 138
    .line 139
    invoke-virtual {v1}, Lojv;->af()Landroid/content/Context;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    invoke-static {v0}, Lrme;->b(Landroid/content/Context;)Z

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    if-eqz v0, :cond_3

    .line 148
    .line 149
    sget-object v0, Lgge;->a:Lxhg;

    .line 150
    .line 151
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    check-cast v0, Lxhd;

    .line 156
    .line 157
    const-string v2, "shouldSkipSmartReply"

    .line 158
    .line 159
    const/16 v3, 0x1df

    .line 160
    .line 161
    invoke-interface {v0, v8, v2, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    check-cast v0, Lxhd;

    .line 166
    .line 167
    const-string v2, "Autofill smart reply suggestions skipped because user consent has been granted to use screen context in writing tools."

    .line 168
    .line 169
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    iget-object v0, v1, Lgge;->b:Lqhw;

    .line 173
    .line 174
    sget-object v2, Lggk;->e:Lggk;

    .line 175
    .line 176
    const/4 v3, 0x3

    .line 177
    new-array v3, v3, [Ljava/lang/Object;

    .line 178
    .line 179
    aput-object v6, v3, v15

    .line 180
    .line 181
    sget-object v4, Lxpy;->b:Lxpy;

    .line 182
    .line 183
    aput-object v4, v3, v13

    .line 184
    .line 185
    const/4 v4, 0x2

    .line 186
    aput-object v10, v3, v4

    .line 187
    .line 188
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v1}, Lgge;->v()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 192
    .line 193
    .line 194
    goto/16 :goto_4

    .line 195
    .line 196
    :cond_3
    :try_start_6
    sget-object v0, Lrbk;->a:Ljava/util/Set;

    .line 197
    .line 198
    new-instance v5, Lrbj;

    .line 199
    .line 200
    invoke-direct {v5}, Lrbj;-><init>()V

    .line 201
    .line 202
    .line 203
    invoke-virtual {v5, v6}, Lrbj;->b(Lrbl;)V

    .line 204
    .line 205
    .line 206
    const-string v0, "Android System"

    .line 207
    .line 208
    invoke-virtual {v5, v0}, Lrbj;->d(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    invoke-static/range {p1 .. p1}, Lgge;->A(Landroid/content/Context;)Z

    .line 212
    .line 213
    .line 214
    move-result v16

    .line 215
    new-instance v3, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 216
    .line 217
    invoke-direct {v3, v14}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 218
    .line 219
    .line 220
    new-array v4, v14, [Landroid/view/View;

    .line 221
    .line 222
    const/4 v0, 0x0

    .line 223
    move-object/from16 v17, v0

    .line 224
    .line 225
    move v0, v15

    .line 226
    move v7, v0

    .line 227
    :goto_1
    if-ge v0, v14, :cond_a

    .line 228
    .line 229
    invoke-interface {v12, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v18

    .line 233
    invoke-static/range {v18 .. v18}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/inputmethod/InlineSuggestion;

    .line 234
    .line 235
    .line 236
    move-result-object v15

    .line 237
    invoke-static {v15}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestion;)Landroid/view/inputmethod/InlineSuggestionInfo;

    .line 238
    .line 239
    .line 240
    move-result-object v18

    .line 241
    invoke-static/range {v18 .. v18}, Lgge;->D(Landroid/view/inputmethod/InlineSuggestionInfo;)Lrbl;

    .line 242
    .line 243
    .line 244
    invoke-static/range {v18 .. v18}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionInfo;)Landroid/widget/inline/InlinePresentationSpec;

    .line 245
    .line 246
    .line 247
    move-result-object v19

    .line 248
    invoke-static/range {v19 .. v19}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/inline/InlinePresentationSpec;)Landroid/util/Size;

    .line 249
    .line 250
    .line 251
    move-result-object v19

    .line 252
    invoke-static/range {v18 .. v18}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionInfo;)Landroid/widget/inline/InlinePresentationSpec;

    .line 253
    .line 254
    .line 255
    move-result-object v20

    .line 256
    invoke-static/range {v20 .. v20}, La$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/widget/inline/InlinePresentationSpec;)Landroid/util/Size;

    .line 257
    .line 258
    .line 259
    move-result-object v20
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 260
    if-nez v17, :cond_6

    .line 261
    .line 262
    :try_start_7
    invoke-static/range {v18 .. v18}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionInfo;)Z

    .line 263
    .line 264
    .line 265
    move-result v21

    .line 266
    if-eqz v21, :cond_6

    .line 267
    .line 268
    invoke-static/range {p1 .. p1}, Lgge;->B(Landroid/content/Context;)I

    .line 269
    .line 270
    .line 271
    move-result v13

    .line 272
    move/from16 v22, v0

    .line 273
    .line 274
    invoke-virtual/range {v19 .. v19}, Landroid/util/Size;->getWidth()I

    .line 275
    .line 276
    .line 277
    move-result v0

    .line 278
    if-ne v0, v13, :cond_4

    .line 279
    .line 280
    invoke-virtual/range {v19 .. v19}, Landroid/util/Size;->getHeight()I

    .line 281
    .line 282
    .line 283
    move-result v0

    .line 284
    if-eq v0, v13, :cond_5

    .line 285
    .line 286
    :cond_4
    invoke-virtual/range {v19 .. v19}, Landroid/util/Size;->getWidth()I

    .line 287
    .line 288
    .line 289
    move-result v0

    .line 290
    invoke-static/range {p1 .. p1}, Lgge;->C(Landroid/content/Context;)I

    .line 291
    .line 292
    .line 293
    move-result v13

    .line 294
    if-gt v0, v13, :cond_7

    .line 295
    .line 296
    :cond_5
    if-nez v16, :cond_7

    .line 297
    .line 298
    new-instance v0, Lkgs;

    .line 299
    .line 300
    const/4 v7, 0x1

    .line 301
    invoke-direct/range {v0 .. v7}, Lkgs;-><init>(Lgge;ILjava/util/concurrent/atomic/AtomicInteger;[Landroid/view/View;Lrbj;Lrbl;I)V

    .line 302
    .line 303
    .line 304
    move-object v13, v3

    .line 305
    move-object/from16 v23, v4

    .line 306
    .line 307
    invoke-virtual/range {p0 .. p0}, Lojv;->af()Landroid/content/Context;

    .line 308
    .line 309
    .line 310
    move-result-object v7

    .line 311
    invoke-static/range {p1 .. p1}, Lgge;->B(Landroid/content/Context;)I

    .line 312
    .line 313
    .line 314
    move-result v1

    .line 315
    invoke-static/range {p1 .. p1}, Lgge;->C(Landroid/content/Context;)I

    .line 316
    .line 317
    .line 318
    move-result v3

    .line 319
    invoke-virtual/range {v19 .. v19}, Landroid/util/Size;->getWidth()I

    .line 320
    .line 321
    .line 322
    move-result v4

    .line 323
    move-object/from16 v17, v0

    .line 324
    .line 325
    invoke-virtual/range {v20 .. v20}, Landroid/util/Size;->getWidth()I

    .line 326
    .line 327
    .line 328
    move-result v0

    .line 329
    invoke-static {v0, v3}, Ljava/lang/Math;->min(II)I

    .line 330
    .line 331
    .line 332
    move-result v0

    .line 333
    invoke-static {v4, v0}, Ljava/lang/Math;->max(II)I

    .line 334
    .line 335
    .line 336
    move-result v0

    .line 337
    invoke-virtual/range {v19 .. v19}, Landroid/util/Size;->getHeight()I

    .line 338
    .line 339
    .line 340
    move-result v3

    .line 341
    invoke-virtual/range {v20 .. v20}, Landroid/util/Size;->getHeight()I

    .line 342
    .line 343
    .line 344
    move-result v4

    .line 345
    invoke-static {v4, v1}, Ljava/lang/Math;->min(II)I

    .line 346
    .line 347
    .line 348
    move-result v1

    .line 349
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 350
    .line 351
    .line 352
    move-result v1

    .line 353
    new-instance v3, Landroid/util/Size;

    .line 354
    .line 355
    invoke-direct {v3, v0, v1}, Landroid/util/Size;-><init>(II)V

    .line 356
    .line 357
    .line 358
    sget-object v0, Lnqi;->b:Lnqi;

    .line 359
    .line 360
    move-object v1, v0

    .line 361
    new-instance v0, Ljbd;

    .line 362
    .line 363
    move-object v4, v5

    .line 364
    const/4 v5, 0x1

    .line 365
    move-object/from16 v19, v6

    .line 366
    .line 367
    move-object/from16 v20, v10

    .line 368
    .line 369
    move-object v10, v1

    .line 370
    move-object v6, v3

    .line 371
    move-object/from16 v3, v17

    .line 372
    .line 373
    move-object/from16 v1, p0

    .line 374
    .line 375
    invoke-direct/range {v0 .. v5}, Ljbd;-><init>(Lgge;ILjava/lang/Runnable;Lrbj;I)V

    .line 376
    .line 377
    .line 378
    move-object v5, v4

    .line 379
    invoke-static {v15, v7, v6, v10, v0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestion;Landroid/content/Context;Landroid/util/Size;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 380
    .line 381
    .line 382
    move-object/from16 v24, v11

    .line 383
    .line 384
    move-object/from16 v18, v12

    .line 385
    .line 386
    move-object/from16 v21, v13

    .line 387
    .line 388
    move-object/from16 v17, v15

    .line 389
    .line 390
    move-object/from16 v6, v19

    .line 391
    .line 392
    move-object/from16 v10, v20

    .line 393
    .line 394
    move/from16 v0, v22

    .line 395
    .line 396
    move-object/from16 v4, v23

    .line 397
    .line 398
    const/4 v7, 0x1

    .line 399
    const/16 v22, 0x1

    .line 400
    .line 401
    move-object/from16 v19, v5

    .line 402
    .line 403
    move-object/from16 v23, v8

    .line 404
    .line 405
    move-object/from16 v20, v9

    .line 406
    .line 407
    goto/16 :goto_3

    .line 408
    .line 409
    :cond_6
    move/from16 v22, v0

    .line 410
    .line 411
    :cond_7
    move-object v13, v3

    .line 412
    move-object/from16 v23, v4

    .line 413
    .line 414
    move-object/from16 v19, v6

    .line 415
    .line 416
    move-object/from16 v20, v10

    .line 417
    .line 418
    :try_start_8
    invoke-static/range {v18 .. v18}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionInfo;)Z

    .line 419
    .line 420
    .line 421
    move-result v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 422
    const/4 v10, 0x1

    .line 423
    if-eqz v0, :cond_8

    .line 424
    .line 425
    if-ne v14, v10, :cond_8

    .line 426
    .line 427
    if-nez v16, :cond_8

    .line 428
    .line 429
    :try_start_9
    sget-object v0, Lgge;->a:Lxhg;

    .line 430
    .line 431
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    check-cast v0, Lxhd;

    .line 436
    .line 437
    const-string v1, "onInlineSuggestionsResponseInternal"

    .line 438
    .line 439
    const/16 v2, 0x1bd

    .line 440
    .line 441
    invoke-interface {v0, v8, v1, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 442
    .line 443
    .line 444
    move-result-object v0

    .line 445
    check-cast v0, Lxhd;

    .line 446
    .line 447
    const-string v1, "The pinned action cannot fit and is skipped since there is no other suggestions."

    .line 448
    .line 449
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 450
    .line 451
    .line 452
    invoke-virtual/range {p0 .. p0}, Lgge;->v()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 453
    .line 454
    .line 455
    move v13, v10

    .line 456
    goto/16 :goto_4

    .line 457
    .line 458
    :cond_8
    :try_start_a
    new-instance v0, Lgfx;

    .line 459
    .line 460
    move-object/from16 v1, p0

    .line 461
    .line 462
    move-object v3, v13

    .line 463
    move-object/from16 v6, v19

    .line 464
    .line 465
    move-object/from16 v4, v23

    .line 466
    .line 467
    invoke-direct/range {v0 .. v7}, Lgfx;-><init>(Lgge;ILjava/util/concurrent/atomic/AtomicInteger;[Landroid/view/View;Lrbj;Lrbl;Z)V

    .line 468
    .line 469
    .line 470
    move-object/from16 v21, v3

    .line 471
    .line 472
    move-object/from16 v19, v5

    .line 473
    .line 474
    move v13, v7

    .line 475
    move-object v1, v9

    .line 476
    invoke-virtual/range {p0 .. p0}, Lojv;->af()Landroid/content/Context;

    .line 477
    .line 478
    .line 479
    move-result-object v9

    .line 480
    move-object v3, v8

    .line 481
    invoke-static {v6}, Lrbk;->b(Lrbl;)Z

    .line 482
    .line 483
    .line 484
    move-result v8

    .line 485
    invoke-static/range {v18 .. v18}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionInfo;)[Ljava/lang/String;

    .line 486
    .line 487
    .line 488
    move-result-object v5
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 489
    if-eqz v5, :cond_9

    .line 490
    .line 491
    :try_start_b
    invoke-static {v5}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 492
    .line 493
    .line 494
    move-result-object v5

    .line 495
    const-string v7, "personalContextMotionEffectSuggestion"

    .line 496
    .line 497
    invoke-interface {v5, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 498
    .line 499
    .line 500
    move-result v5
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 501
    if-eqz v5, :cond_9

    .line 502
    .line 503
    move-object v5, v4

    .line 504
    move v4, v10

    .line 505
    goto :goto_2

    .line 506
    :catchall_0
    move-exception v0

    .line 507
    move-object v1, v0

    .line 508
    move-object/from16 v24, v11

    .line 509
    .line 510
    goto :goto_7

    .line 511
    :cond_9
    move-object v5, v4

    .line 512
    const/4 v4, 0x0

    .line 513
    :goto_2
    :try_start_c
    new-instance v7, Landroid/util/Size;

    .line 514
    .line 515
    const/4 v10, -0x2

    .line 516
    invoke-direct {v7, v10, v10}, Landroid/util/Size;-><init>(II)V

    .line 517
    .line 518
    .line 519
    sget-object v10, Lnqi;->b:Lnqi;

    .line 520
    .line 521
    move-object/from16 v23, v3

    .line 522
    .line 523
    move-object v3, v0

    .line 524
    new-instance v0, Lgfy;
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 525
    .line 526
    move-object/from16 v24, v11

    .line 527
    .line 528
    move-object/from16 v18, v12

    .line 529
    .line 530
    move-object v11, v7

    .line 531
    move-object v12, v10

    .line 532
    move-object/from16 v10, v20

    .line 533
    .line 534
    move-object/from16 v20, v1

    .line 535
    .line 536
    move-object v7, v6

    .line 537
    move/from16 v6, v22

    .line 538
    .line 539
    const/16 v22, 0x1

    .line 540
    .line 541
    move-object/from16 v1, p0

    .line 542
    .line 543
    :try_start_d
    invoke-direct/range {v0 .. v10}, Lgfy;-><init>(Lgge;ILjava/lang/Runnable;Z[Landroid/view/View;ILrbl;ZLandroid/content/Context;Ljava/lang/String;)V

    .line 544
    .line 545
    .line 546
    move-object v1, v0

    .line 547
    move-object v4, v5

    .line 548
    move v0, v6

    .line 549
    move-object v6, v7

    .line 550
    invoke-static {v15, v9, v11, v12, v1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestion;Landroid/content/Context;Landroid/util/Size;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_1

    .line 551
    .line 552
    .line 553
    move v7, v13

    .line 554
    :goto_3
    add-int/lit8 v0, v0, 0x1

    .line 555
    .line 556
    move-object/from16 v1, p0

    .line 557
    .line 558
    move-object/from16 v12, v18

    .line 559
    .line 560
    move-object/from16 v5, v19

    .line 561
    .line 562
    move-object/from16 v9, v20

    .line 563
    .line 564
    move-object/from16 v3, v21

    .line 565
    .line 566
    move/from16 v13, v22

    .line 567
    .line 568
    move-object/from16 v8, v23

    .line 569
    .line 570
    move-object/from16 v11, v24

    .line 571
    .line 572
    goto/16 :goto_1

    .line 573
    .line 574
    :catchall_1
    move-exception v0

    .line 575
    goto :goto_6

    .line 576
    :cond_a
    :goto_4
    move-object/from16 v24, v11

    .line 577
    .line 578
    :goto_5
    invoke-virtual/range {v24 .. v24}, Lrxm;->close()V

    .line 579
    .line 580
    .line 581
    return v13

    .line 582
    :catchall_2
    move-exception v0

    .line 583
    move-object/from16 v24, v11

    .line 584
    .line 585
    :goto_6
    move-object v1, v0

    .line 586
    :goto_7
    :try_start_e
    invoke-virtual/range {v24 .. v24}, Lrxm;->close()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 587
    .line 588
    .line 589
    goto :goto_8

    .line 590
    :catchall_3
    move-exception v0

    .line 591
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 592
    .line 593
    .line 594
    :goto_8
    throw v1
.end method
