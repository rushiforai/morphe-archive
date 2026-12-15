.class public final Lsyv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static final z:Lvki;


# instance fields
.field public final b:Labso;

.field public final c:Labso;

.field public final d:Labso;

.field private final e:Landroid/content/Context;

.field private final f:Ltip;

.field private final g:Labso;

.field private final h:Labso;

.field private final i:Labso;

.field private final j:Ltjc;

.field private final k:Labso;

.field private final l:Labso;

.field private final m:Lszj;

.field private final n:Lsyi;

.field private final o:Ladci;

.field private final p:Ljava/util/Set;

.field private final q:Landroid/view/accessibility/AccessibilityManager;

.field private final r:Ltfc;

.field private final s:Lvet;

.field private final t:Lucg;

.field private final u:Lucg;

.field private final v:Lucg;

.field private final w:Llhc;

.field private final x:Llhc;

.field private final y:Lvki;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lvki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsyv;->z:Lvki;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lsyv;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Llhc;Lvet;Labso;Lucg;Lucg;Ltip;Lucg;Labso;Labso;Llhc;Labso;Labso;Lvki;Ltfc;Ltjc;Labso;Labso;Lszj;Lsyi;Labso;Ladci;Ljava/util/Set;)V
    .locals 17

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-object/from16 v4, p4

    move-object/from16 v5, p6

    move-object/from16 v6, p7

    move-object/from16 v7, p9

    move-object/from16 v8, p10

    move-object/from16 v9, p11

    move-object/from16 v10, p12

    move-object/from16 v11, p13

    move-object/from16 v12, p15

    move-object/from16 v13, p16

    move-object/from16 v14, p17

    move-object/from16 v15, p23

    if-nez v2, :cond_0

    .line 1
    const-string v16, "keyboardGlobalState"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    if-nez v3, :cond_1

    const-string v16, "workProfileChecker"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_1
    if-nez v4, :cond_2

    const-string v16, "dataProvider"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_2
    if-nez v5, :cond_3

    const-string v16, "sbgConfigFactory"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_3
    if-nez v6, :cond_4

    const-string v16, "sbgChecker"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_4
    if-nez v7, :cond_5

    const-string v16, "speechEnhancementModelDownloadHelper"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_5
    if-nez v8, :cond_6

    const-string v16, "eligibilityLogger"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_6
    if-nez v9, :cond_7

    const-string v16, "eligibilityMessageV2BuilderFactory"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_7
    if-nez v10, :cond_8

    const-string v16, "languageDownloadQueue"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_8
    if-nez v11, :cond_9

    const-string v16, "languageDownloadTracker"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_9
    if-nez v12, :cond_a

    const-string v16, "multilangConditionManager"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_a
    if-nez v13, :cond_b

    const-string v16, "asrProviderChoice"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_b
    if-nez v14, :cond_c

    const-string v16, "multilangDictationUsageTracker"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_c
    if-nez p18, :cond_d

    const-string v16, "correctionLearningInitializer"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_d
    if-nez p21, :cond_e

    const-string v16, "dataDownloadListener"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_e
    if-nez p22, :cond_f

    const-string v16, "lightweightScope"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_f
    if-nez v15, :cond_10

    const-string v16, "supportedLocales"

    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    :cond_10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput-object v1, v0, Lsyv;->e:Landroid/content/Context;

    iput-object v2, v0, Lsyv;->x:Llhc;

    iput-object v3, v0, Lsyv;->s:Lvet;

    iput-object v4, v0, Lsyv;->b:Labso;

    move-object/from16 v2, p5

    iput-object v2, v0, Lsyv;->t:Lucg;

    iput-object v5, v0, Lsyv;->u:Lucg;

    iput-object v6, v0, Lsyv;->f:Ltip;

    move-object/from16 v2, p8

    iput-object v2, v0, Lsyv;->v:Lucg;

    iput-object v7, v0, Lsyv;->c:Labso;

    iput-object v8, v0, Lsyv;->g:Labso;

    iput-object v9, v0, Lsyv;->w:Llhc;

    iput-object v10, v0, Lsyv;->h:Labso;

    iput-object v11, v0, Lsyv;->i:Labso;

    move-object/from16 v2, p14

    iput-object v2, v0, Lsyv;->y:Lvki;

    iput-object v12, v0, Lsyv;->r:Ltfc;

    iput-object v13, v0, Lsyv;->j:Ltjc;

    iput-object v14, v0, Lsyv;->k:Labso;

    move-object/from16 v2, p18

    iput-object v2, v0, Lsyv;->l:Labso;

    move-object/from16 v2, p19

    iput-object v2, v0, Lsyv;->m:Lszj;

    move-object/from16 v2, p20

    iput-object v2, v0, Lsyv;->n:Lsyi;

    move-object/from16 v2, p21

    iput-object v2, v0, Lsyv;->d:Labso;

    move-object/from16 v2, p22

    iput-object v2, v0, Lsyv;->o:Ladci;

    iput-object v15, v0, Lsyv;->p:Ljava/util/Set;

    const-string v2, "accessibility"

    .line 2
    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_11

    const-string v2, "null cannot be cast to non-null type android.view.accessibility.AccessibilityManager"

    .line 3
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 4
    :cond_11
    check-cast v1, Landroid/view/accessibility/AccessibilityManager;

    iput-object v1, v0, Lsyv;->q:Landroid/view/accessibility/AccessibilityManager;

    return-void
.end method


# virtual methods
.method public final a(Lesx;)Lycb;
    .locals 4

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "configurationData"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lsyv;->o:Ladci;

    .line 9
    .line 10
    new-instance v1, Lbvc;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    const/16 v3, 0xa

    .line 14
    .line 15
    invoke-direct {v1, p0, p1, v2, v3}, Lbvc;-><init>(Lsyv;Lesx;Lacvx;I)V

    .line 16
    .line 17
    .line 18
    const/4 p0, 0x3

    .line 19
    const/4 p1, 0x0

    .line 20
    invoke-static {v0, p1, v1, p0}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final b(Lesx;Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    instance-of v0, p2, Lsyj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lsyj;

    .line 7
    .line 8
    iget v1, v0, Lsyj;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsyj;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsyj;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lsyj;-><init>(Lsyv;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lsyj;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsyj;->d:I

    .line 30
    .line 31
    const/4 v3, 0x2

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_3

    .line 34
    .line 35
    if-eq v2, v4, :cond_2

    .line 36
    .line 37
    if-ne v2, v3, :cond_1

    .line 38
    .line 39
    iget-object p0, v0, Lsyj;->e:Ljava/lang/String;

    .line 40
    .line 41
    iget-object p1, v0, Lsyj;->a:Ljava/lang/Object;

    .line 42
    .line 43
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    goto :goto_2

    .line 47
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 50
    .line 51
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0

    .line 55
    :cond_2
    iget-object p0, v0, Lsyj;->e:Ljava/lang/String;

    .line 56
    .line 57
    iget-object p1, v0, Lsyj;->a:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    iget-boolean p2, p1, Lesx;->s:Z

    .line 67
    .line 68
    const-string v2, "checkGboardSettingsEligibility"

    .line 69
    .line 70
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 71
    .line 72
    const-string v6, "EligibilityChecker.kt"

    .line 73
    .line 74
    if-eqz p2, :cond_4

    .line 75
    .line 76
    sget-object p1, Lsyv;->a:Lxhg;

    .line 77
    .line 78
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    const/16 p2, 0x16c

    .line 83
    .line 84
    invoke-interface {p1, v5, v2, p2, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    check-cast p1, Lxhd;

    .line 89
    .line 90
    iput-object p1, v0, Lsyj;->a:Ljava/lang/Object;

    .line 91
    .line 92
    const-string p2, "Dictation is not enabled because Gboard\'s voice typing setting is disabled. workprofile=%s [SD]"

    .line 93
    .line 94
    iput-object p2, v0, Lsyj;->e:Ljava/lang/String;

    .line 95
    .line 96
    iput v4, v0, Lsyj;->d:I

    .line 97
    .line 98
    invoke-virtual {p0, v0}, Lsyv;->k(Lacvx;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    if-eq p0, v1, :cond_6

    .line 103
    .line 104
    move-object v7, p2

    .line 105
    move-object p2, p0

    .line 106
    move-object p0, v7

    .line 107
    :goto_1
    invoke-interface {p1, p0, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    sget-object v1, Lkxh;->i:Lkxh;

    .line 111
    .line 112
    goto :goto_3

    .line 113
    :cond_4
    iget-boolean p1, p1, Lesx;->r:Z

    .line 114
    .line 115
    if-nez p1, :cond_5

    .line 116
    .line 117
    sget-object p1, Lsyv;->a:Lxhg;

    .line 118
    .line 119
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    const/16 p2, 0x175

    .line 124
    .line 125
    invoke-interface {p1, v5, v2, p2, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    check-cast p1, Lxhd;

    .line 130
    .line 131
    iput-object p1, v0, Lsyj;->a:Ljava/lang/Object;

    .line 132
    .line 133
    const-string p2, "Dictation is not enabled because Gboard\'s Assistant voice typing setting is disabled. workprofile=%s [SD]"

    .line 134
    .line 135
    iput-object p2, v0, Lsyj;->e:Ljava/lang/String;

    .line 136
    .line 137
    iput v3, v0, Lsyj;->d:I

    .line 138
    .line 139
    invoke-virtual {p0, v0}, Lsyv;->k(Lacvx;)Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    if-eq p0, v1, :cond_6

    .line 144
    .line 145
    move-object v7, p2

    .line 146
    move-object p2, p0

    .line 147
    move-object p0, v7

    .line 148
    :goto_2
    invoke-interface {p1, p0, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    sget-object v1, Lkxh;->h:Lkxh;

    .line 152
    .line 153
    goto :goto_3

    .line 154
    :cond_5
    sget-object v1, Lkxh;->b:Lkxh;

    .line 155
    .line 156
    :cond_6
    :goto_3
    return-object v1
.end method

.method public final c(Ljava/util/Locale;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p2, Lsyk;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lsyk;

    .line 7
    .line 8
    iget v1, v0, Lsyk;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsyk;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsyk;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lsyk;-><init>(Lsyv;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lsyk;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsyk;->d:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p0, v0, Lsyk;->g:Ljava/lang/String;

    .line 37
    .line 38
    iget-object p1, v0, Lsyk;->f:Ljava/util/Locale;

    .line 39
    .line 40
    iget-object v1, v0, Lsyk;->e:Ljava/lang/String;

    .line 41
    .line 42
    iget-object v0, v0, Lsyk;->a:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 49
    .line 50
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 51
    .line 52
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    throw p0

    .line 56
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    iget-object v4, p0, Lsyv;->p:Ljava/util/Set;

    .line 60
    .line 61
    invoke-interface {v4, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    if-nez p2, :cond_3

    .line 66
    .line 67
    sget-object p2, Lsyv;->a:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p2

    .line 73
    const/16 v2, 0x206

    .line 74
    .line 75
    const-string v5, "EligibilityChecker.kt"

    .line 76
    .line 77
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 78
    .line 79
    const-string v7, "checkLocaleEligibility"

    .line 80
    .line 81
    invoke-interface {p2, v6, v7, v2, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    check-cast p2, Lxhd;

    .line 86
    .line 87
    const/4 v8, 0x0

    .line 88
    const/16 v9, 0x3e

    .line 89
    .line 90
    const-string v5, ","

    .line 91
    .line 92
    const/4 v6, 0x0

    .line 93
    const/4 v7, 0x0

    .line 94
    invoke-static/range {v4 .. v9}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    iput-object p2, v0, Lsyk;->a:Ljava/lang/Object;

    .line 99
    .line 100
    const-string v4, "Dictation is not enabled for unsupported keyboard locale: %s; supported locales: %s. workprofile=%s [SD]"

    .line 101
    .line 102
    iput-object v4, v0, Lsyk;->e:Ljava/lang/String;

    .line 103
    .line 104
    iput-object p1, v0, Lsyk;->f:Ljava/util/Locale;

    .line 105
    .line 106
    iput-object v2, v0, Lsyk;->g:Ljava/lang/String;

    .line 107
    .line 108
    iput v3, v0, Lsyk;->d:I

    .line 109
    .line 110
    invoke-virtual {p0, v0}, Lsyv;->k(Lacvx;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    if-eq p0, v1, :cond_4

    .line 115
    .line 116
    move-object v0, p2

    .line 117
    move-object v1, v4

    .line 118
    move-object p2, p0

    .line 119
    move-object p0, v2

    .line 120
    :goto_1
    invoke-interface {v0, v1, p1, p0, p2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    sget-object v1, Lkxh;->w:Lkxh;

    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_3
    sget-object v1, Lkxh;->b:Lkxh;

    .line 127
    .line 128
    :cond_4
    :goto_2
    return-object v1
.end method

.method public final d(Ljava/util/Locale;Lesx;Lacvx;)Ljava/lang/Object;
    .locals 12

    .line 1
    instance-of v0, p3, Lsyl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lsyl;

    .line 7
    .line 8
    iget v1, v0, Lsyl;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsyl;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsyl;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lsyl;-><init>(Lsyv;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lsyl;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsyl;->d:I

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    const/4 v4, 0x0

    .line 33
    const/4 v5, 0x0

    .line 34
    const/4 v6, 0x2

    .line 35
    const/4 v7, 0x1

    .line 36
    if-eqz v2, :cond_3

    .line 37
    .line 38
    if-eq v2, v7, :cond_2

    .line 39
    .line 40
    if-ne v2, v6, :cond_1

    .line 41
    .line 42
    iget-object p1, v0, Lsyl;->h:Ljava/lang/String;

    .line 43
    .line 44
    iget-object p2, v0, Lsyl;->g:Ljava/lang/String;

    .line 45
    .line 46
    iget-object v1, v0, Lsyl;->a:Ljava/lang/Object;

    .line 47
    .line 48
    iget-object v2, v0, Lsyl;->f:Ljava/lang/String;

    .line 49
    .line 50
    iget-object v0, v0, Lsyl;->e:Ljava/util/Locale;

    .line 51
    .line 52
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    move-object v8, v0

    .line 56
    move-object v9, v2

    .line 57
    goto/16 :goto_2

    .line 58
    .line 59
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 60
    .line 61
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 62
    .line 63
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw p0

    .line 67
    :cond_2
    iget-object p1, v0, Lsyl;->e:Ljava/util/Locale;

    .line 68
    .line 69
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_3
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    iget-boolean p2, p2, Lesx;->I:Z

    .line 77
    .line 78
    if-nez p2, :cond_7

    .line 79
    .line 80
    iget-object p2, p0, Lsyv;->b:Labso;

    .line 81
    .line 82
    invoke-interface {p2}, Labso;->get()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object p2

    .line 86
    check-cast p2, Lspq;

    .line 87
    .line 88
    if-nez p1, :cond_4

    .line 89
    .line 90
    const-string p3, "locale"

    .line 91
    .line 92
    invoke-static {p3}, Lacyo;->i(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    :cond_4
    iget-object p3, p2, Lspq;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 96
    .line 97
    invoke-virtual {p3, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    check-cast v2, Lycb;

    .line 102
    .line 103
    if-nez v2, :cond_6

    .line 104
    .line 105
    iget-object v2, p2, Lspq;->g:Ljava/lang/Object;

    .line 106
    .line 107
    monitor-enter v2

    .line 108
    :try_start_0
    invoke-virtual {p3, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v8

    .line 112
    check-cast v8, Lycb;

    .line 113
    .line 114
    if-nez v8, :cond_5

    .line 115
    .line 116
    iget-object v8, p2, Lspq;->d:Ladci;

    .line 117
    .line 118
    new-instance v9, Lbvc;

    .line 119
    .line 120
    const/16 v10, 0x9

    .line 121
    .line 122
    invoke-direct {v9, p2, p1, v5, v10}, Lbvc;-><init>(Lspq;Ljava/util/Locale;Lacvx;I)V

    .line 123
    .line 124
    .line 125
    invoke-static {v8, v4, v9, v3}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 126
    .line 127
    .line 128
    move-result-object v8

    .line 129
    invoke-interface {p3, p1, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    new-instance p3, Lcyc;

    .line 133
    .line 134
    const/16 v9, 0xf

    .line 135
    .line 136
    invoke-direct {p3, p2, p1, v8, v9}, Lcyc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 137
    .line 138
    .line 139
    sget-object p2, Lyav;->a:Lyav;

    .line 140
    .line 141
    invoke-interface {v8, p3, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 142
    .line 143
    .line 144
    :cond_5
    monitor-exit v2

    .line 145
    move-object v2, v8

    .line 146
    :cond_6
    const-string p2, "areAllDataFilesAvailable(...)"

    .line 147
    .line 148
    invoke-static {v2, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    iput-object p1, v0, Lsyl;->e:Ljava/util/Locale;

    .line 152
    .line 153
    iput v7, v0, Lsyl;->d:I

    .line 154
    .line 155
    invoke-static {v2, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object p3

    .line 159
    if-eq p3, v1, :cond_8

    .line 160
    .line 161
    :goto_1
    check-cast p3, Ljava/lang/Boolean;

    .line 162
    .line 163
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 164
    .line 165
    .line 166
    move-result p2

    .line 167
    if-nez p2, :cond_7

    .line 168
    .line 169
    invoke-virtual {p1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object p2

    .line 173
    const-string p3, "toLanguageTag(...)"

    .line 174
    .line 175
    invoke-static {p2, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    sget-object p3, Lsyv;->a:Lxhg;

    .line 179
    .line 180
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object p3

    .line 184
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 185
    .line 186
    const-string v7, "checkModelsEligibility"

    .line 187
    .line 188
    const/16 v8, 0x1e9

    .line 189
    .line 190
    const-string v9, "EligibilityChecker.kt"

    .line 191
    .line 192
    invoke-interface {p3, v2, v7, v8, v9}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 193
    .line 194
    .line 195
    move-result-object p3

    .line 196
    check-cast p3, Lxhd;

    .line 197
    .line 198
    iput-object p1, v0, Lsyl;->e:Ljava/util/Locale;

    .line 199
    .line 200
    iput-object p2, v0, Lsyl;->f:Ljava/lang/String;

    .line 201
    .line 202
    iput-object p3, v0, Lsyl;->a:Ljava/lang/Object;

    .line 203
    .line 204
    const-string v2, "Dictation is not enabled because some data files are not downloaded for %s. workprofile=%s [SD]"

    .line 205
    .line 206
    iput-object v2, v0, Lsyl;->g:Ljava/lang/String;

    .line 207
    .line 208
    iput-object p2, v0, Lsyl;->h:Ljava/lang/String;

    .line 209
    .line 210
    iput v6, v0, Lsyl;->d:I

    .line 211
    .line 212
    invoke-virtual {p0, v0}, Lsyv;->k(Lacvx;)Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    if-eq v0, v1, :cond_8

    .line 217
    .line 218
    move-object v8, p1

    .line 219
    move-object p1, p2

    .line 220
    move-object v9, p1

    .line 221
    move-object v1, p3

    .line 222
    move-object p3, v0

    .line 223
    move-object p2, v2

    .line 224
    :goto_2
    invoke-interface {v1, p2, p1, p3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    iget-object p1, p0, Lsyv;->o:Ladci;

    .line 228
    .line 229
    new-instance v6, Lbta;

    .line 230
    .line 231
    const/4 v10, 0x0

    .line 232
    const/4 v11, 0x5

    .line 233
    move-object v7, p0

    .line 234
    invoke-direct/range {v6 .. v11}, Lbta;-><init>(Lsyv;Ljava/util/Locale;Ljava/lang/String;Lacvx;I)V

    .line 235
    .line 236
    .line 237
    invoke-static {p1, v5, v4, v6, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 238
    .line 239
    .line 240
    sget-object v1, Lkxh;->v:Lkxh;

    .line 241
    .line 242
    goto :goto_3

    .line 243
    :catchall_0
    move-exception v0

    .line 244
    move-object p0, v0

    .line 245
    monitor-exit v2

    .line 246
    throw p0

    .line 247
    :cond_7
    sget-object v1, Lkxh;->b:Lkxh;

    .line 248
    .line 249
    :cond_8
    :goto_3
    return-object v1
.end method

.method public final e(Lesx;Ljava/util/Locale;Lkxh;Lkzh;Lacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    instance-of v0, p5, Lsym;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p5

    .line 6
    check-cast v0, Lsym;

    .line 7
    .line 8
    iget v1, v0, Lsym;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsym;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsym;

    .line 21
    .line 22
    invoke-direct {v0, p0, p5}, Lsym;-><init>(Lsyv;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p5, v0, Lsym;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsym;->c:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    const/4 v4, 0x3

    .line 33
    const/4 v5, 0x2

    .line 34
    const/4 v6, 0x1

    .line 35
    if-eqz v2, :cond_4

    .line 36
    .line 37
    if-eq v2, v6, :cond_3

    .line 38
    .line 39
    if-eq v2, v5, :cond_2

    .line 40
    .line 41
    if-ne v2, v4, :cond_1

    .line 42
    .line 43
    iget-object p1, v0, Lsym;->e:Ljava/util/Locale;

    .line 44
    .line 45
    iget-object p2, v0, Lsym;->d:Lesx;

    .line 46
    .line 47
    invoke-static {p5}, Lacsp;->P(Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    goto/16 :goto_3

    .line 51
    .line 52
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 53
    .line 54
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 55
    .line 56
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p0

    .line 60
    :cond_2
    iget-object p1, v0, Lsym;->f:Lkzh;

    .line 61
    .line 62
    iget-object p2, v0, Lsym;->e:Ljava/util/Locale;

    .line 63
    .line 64
    iget-object p3, v0, Lsym;->d:Lesx;

    .line 65
    .line 66
    invoke-static {p5}, Lacsp;->P(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    move-object p4, p1

    .line 70
    move-object p1, p3

    .line 71
    goto :goto_2

    .line 72
    :cond_3
    iget-object p4, v0, Lsym;->f:Lkzh;

    .line 73
    .line 74
    iget-object p2, v0, Lsym;->e:Ljava/util/Locale;

    .line 75
    .line 76
    iget-object p1, v0, Lsym;->d:Lesx;

    .line 77
    .line 78
    invoke-static {p5}, Lacsp;->P(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_4
    invoke-static {p5}, Lacsp;->P(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    if-nez p3, :cond_5

    .line 86
    .line 87
    iput-object p1, v0, Lsym;->d:Lesx;

    .line 88
    .line 89
    iput-object p2, v0, Lsym;->e:Ljava/util/Locale;

    .line 90
    .line 91
    iput-object p4, v0, Lsym;->f:Lkzh;

    .line 92
    .line 93
    iput v6, v0, Lsym;->c:I

    .line 94
    .line 95
    invoke-virtual {p0, p2, v0}, Lsyv;->c(Ljava/util/Locale;Lacvx;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p5

    .line 99
    if-eq p5, v1, :cond_d

    .line 100
    .line 101
    :goto_1
    move-object p3, p5

    .line 102
    check-cast p3, Lkxh;

    .line 103
    .line 104
    sget-object p5, Lkxh;->b:Lkxh;

    .line 105
    .line 106
    if-ne p3, p5, :cond_5

    .line 107
    .line 108
    iput-object p1, v0, Lsym;->d:Lesx;

    .line 109
    .line 110
    iput-object p2, v0, Lsym;->e:Ljava/util/Locale;

    .line 111
    .line 112
    iput-object p4, v0, Lsym;->f:Lkzh;

    .line 113
    .line 114
    iput v5, v0, Lsym;->c:I

    .line 115
    .line 116
    invoke-virtual {p0, p2, p1, v0}, Lsyv;->d(Ljava/util/Locale;Lesx;Lacvx;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object p5

    .line 120
    if-eq p5, v1, :cond_d

    .line 121
    .line 122
    :goto_2
    move-object p3, p5

    .line 123
    check-cast p3, Lkxh;

    .line 124
    .line 125
    :cond_5
    sget-object p5, Lkxh;->b:Lkxh;

    .line 126
    .line 127
    if-eq p3, p5, :cond_6

    .line 128
    .line 129
    move-object v1, p3

    .line 130
    return-object v1

    .line 131
    :cond_6
    if-nez p4, :cond_7

    .line 132
    .line 133
    iget-object p3, p0, Lsyv;->f:Ltip;

    .line 134
    .line 135
    iget-object p4, p0, Lsyv;->u:Lucg;

    .line 136
    .line 137
    invoke-virtual {p4, p1, p2}, Lucg;->A(Lesx;Ljava/util/Locale;)Ltic;

    .line 138
    .line 139
    .line 140
    move-result-object p4

    .line 141
    invoke-virtual {p3, p4}, Ltip;->d(Ltic;)Lycb;

    .line 142
    .line 143
    .line 144
    move-result-object p3

    .line 145
    iput-object p1, v0, Lsym;->d:Lesx;

    .line 146
    .line 147
    iput-object p2, v0, Lsym;->e:Ljava/util/Locale;

    .line 148
    .line 149
    iput-object v3, v0, Lsym;->f:Lkzh;

    .line 150
    .line 151
    iput v4, v0, Lsym;->c:I

    .line 152
    .line 153
    invoke-static {p3, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object p5

    .line 157
    if-eq p5, v1, :cond_d

    .line 158
    .line 159
    move-object v8, p2

    .line 160
    move-object p2, p1

    .line 161
    move-object p1, v8

    .line 162
    :goto_3
    const-string p3, "await(...)"

    .line 163
    .line 164
    invoke-static {p5, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    move-object p4, p5

    .line 168
    check-cast p4, Lkzh;

    .line 169
    .line 170
    move-object v8, p2

    .line 171
    move-object p2, p1

    .line 172
    move-object p1, v8

    .line 173
    :cond_7
    iget-object p3, p0, Lsyv;->s:Lvet;

    .line 174
    .line 175
    invoke-virtual {p3}, Lvet;->f()Z

    .line 176
    .line 177
    .line 178
    move-result p3

    .line 179
    invoke-static {p4, p2, p3}, Lsyz;->a(Lkzh;Ljava/util/Locale;Z)Lkxh;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    sget-object p3, Lkxh;->D:Lkxh;

    .line 184
    .line 185
    const-string p4, "checkSbgEligibility"

    .line 186
    .line 187
    const-string p5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 188
    .line 189
    const-string v0, "EligibilityChecker.kt"

    .line 190
    .line 191
    if-ne v1, p3, :cond_c

    .line 192
    .line 193
    if-nez p1, :cond_8

    .line 194
    .line 195
    const-string p3, "configurationData"

    .line 196
    .line 197
    invoke-static {p3}, Lacyo;->i(Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    :cond_8
    invoke-static {p1}, Lvki;->aT(Lesx;)Ljava/util/List;

    .line 201
    .line 202
    .line 203
    move-result-object p1

    .line 204
    new-instance p3, Ljava/util/ArrayList;

    .line 205
    .line 206
    invoke-interface {p1}, Ljava/util/Collection;->size()I

    .line 207
    .line 208
    .line 209
    move-result v2

    .line 210
    invoke-direct {p3, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 211
    .line 212
    .line 213
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 214
    .line 215
    .line 216
    move-result-object p1

    .line 217
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 218
    .line 219
    .line 220
    move-result v2

    .line 221
    if-eqz v2, :cond_9

    .line 222
    .line 223
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v2

    .line 227
    check-cast v2, Ljava/lang/String;

    .line 228
    .line 229
    invoke-static {v2}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 230
    .line 231
    .line 232
    move-result-object v2

    .line 233
    invoke-interface {p3, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 234
    .line 235
    .line 236
    goto :goto_4

    .line 237
    :cond_9
    invoke-static {p3}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 238
    .line 239
    .line 240
    move-result-object p1

    .line 241
    iget-object p3, p0, Lsyv;->p:Ljava/util/Set;

    .line 242
    .line 243
    invoke-static {p1, p3}, Lzws;->bh(Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 244
    .line 245
    .line 246
    move-result-object p1

    .line 247
    new-instance p3, Ljava/util/ArrayList;

    .line 248
    .line 249
    invoke-interface {p1}, Ljava/util/Collection;->size()I

    .line 250
    .line 251
    .line 252
    move-result v2

    .line 253
    invoke-direct {p3, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 254
    .line 255
    .line 256
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 257
    .line 258
    .line 259
    move-result-object p1

    .line 260
    :goto_5
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 261
    .line 262
    .line 263
    move-result v2

    .line 264
    if-eqz v2, :cond_a

    .line 265
    .line 266
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v2

    .line 270
    check-cast v2, Ljava/util/Locale;

    .line 271
    .line 272
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 273
    .line 274
    .line 275
    move-result-object v2

    .line 276
    invoke-interface {p3, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 277
    .line 278
    .line 279
    goto :goto_5

    .line 280
    :cond_a
    invoke-interface {p3}, Ljava/util/List;->size()I

    .line 281
    .line 282
    .line 283
    move-result p1

    .line 284
    int-to-long v4, p1

    .line 285
    const-wide/16 v6, 0x3

    .line 286
    .line 287
    cmp-long p1, v4, v6

    .line 288
    .line 289
    if-gtz p1, :cond_b

    .line 290
    .line 291
    iget-object p0, p0, Lsyv;->h:Labso;

    .line 292
    .line 293
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    const-string p1, "get(...)"

    .line 298
    .line 299
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    check-cast p0, Ltdk;

    .line 303
    .line 304
    invoke-virtual {p2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object p1

    .line 308
    const-string p2, "toLanguageTag(...)"

    .line 309
    .line 310
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    sget-object p2, Ltee;->c:Ltee;

    .line 314
    .line 315
    invoke-virtual {p0, p1, p2, v3}, Ltdk;->c(Ljava/lang/String;Ltee;Ljava/util/function/Consumer;)V

    .line 316
    .line 317
    .line 318
    goto :goto_6

    .line 319
    :cond_b
    sget-object p0, Lsyv;->a:Lxhg;

    .line 320
    .line 321
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    const/16 p1, 0x1af

    .line 326
    .line 327
    invoke-interface {p0, p5, p4, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    check-cast p0, Lxhd;

    .line 332
    .line 333
    invoke-interface {p3}, Ljava/util/List;->size()I

    .line 334
    .line 335
    .line 336
    move-result p1

    .line 337
    const-string p2, "Not downloading LP since user has too many locales (%s) [SD]"

    .line 338
    .line 339
    invoke-interface {p0, p2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 340
    .line 341
    .line 342
    :cond_c
    :goto_6
    sget-object p0, Lsnk;->W:Lomh;

    .line 343
    .line 344
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    check-cast p0, Ljava/lang/Boolean;

    .line 349
    .line 350
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 351
    .line 352
    .line 353
    move-result p0

    .line 354
    if-eqz p0, :cond_d

    .line 355
    .line 356
    const/4 p0, 0x0

    .line 357
    invoke-static {p0}, Ltma;->d(Z)Z

    .line 358
    .line 359
    .line 360
    move-result p0

    .line 361
    if-eqz p0, :cond_d

    .line 362
    .line 363
    sget-object p0, Lsyv;->a:Lxhg;

    .line 364
    .line 365
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 366
    .line 367
    .line 368
    move-result-object p0

    .line 369
    const/16 p1, 0x1b6

    .line 370
    .line 371
    invoke-interface {p0, p5, p4, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 372
    .line 373
    .line 374
    move-result-object p0

    .line 375
    check-cast p0, Lxhd;

    .line 376
    .line 377
    const-string p1, "Dictation is disabled because network connection is detected. [SD]"

    .line 378
    .line 379
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 380
    .line 381
    .line 382
    sget-object v1, Lkxh;->S:Lkxh;

    .line 383
    .line 384
    :cond_d
    return-object v1
.end method

.method public final f(Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p1, Lsyn;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lsyn;

    .line 7
    .line 8
    iget v1, v0, Lsyn;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsyn;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsyn;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lsyn;-><init>(Lsyv;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lsyn;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsyn;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lsyv;->s:Lvet;

    .line 52
    .line 53
    iput v3, v0, Lsyn;->c:I

    .line 54
    .line 55
    invoke-virtual {p0, v0}, Lvet;->e(Lacvx;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    if-eq p1, v1, :cond_5

    .line 60
    .line 61
    :goto_1
    check-cast p1, Ljava/lang/Boolean;

    .line 62
    .line 63
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    if-nez p0, :cond_3

    .line 68
    .line 69
    const/4 v1, 0x0

    .line 70
    goto :goto_2

    .line 71
    :cond_3
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 72
    .line 73
    const/16 p1, 0x20

    .line 74
    .line 75
    if-lt p0, p1, :cond_4

    .line 76
    .line 77
    sget-object v1, Lkxh;->b:Lkxh;

    .line 78
    .line 79
    goto :goto_2

    .line 80
    :cond_4
    sget-object p0, Lsyv;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    const/16 p1, 0x1d6

    .line 87
    .line 88
    const-string v0, "EligibilityChecker.kt"

    .line 89
    .line 90
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 91
    .line 92
    const-string v2, "checkWorkProfileEligibility"

    .line 93
    .line 94
    invoke-interface {p0, v1, v2, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    check-cast p0, Lxhd;

    .line 99
    .line 100
    const-string p1, "Dictation is not enabled in work profile because Android version is too old. [SD]"

    .line 101
    .line 102
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    sget-object v1, Lkxh;->A:Lkxh;

    .line 106
    .line 107
    :cond_5
    :goto_2
    return-object v1
.end method

.method public final g(Lesx;Lacvx;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    instance-of v3, v2, Lsyo;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Lsyo;

    .line 13
    .line 14
    iget v4, v3, Lsyo;->d:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Lsyo;->d:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Lsyo;

    .line 27
    .line 28
    invoke-direct {v3, v1, v2}, Lsyo;-><init>(Lsyv;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object v2, v3, Lsyo;->b:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v4, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v5, v3, Lsyo;->d:I

    .line 36
    .line 37
    const/4 v7, 0x4

    .line 38
    const/4 v8, 0x3

    .line 39
    const/4 v9, 0x2

    .line 40
    const/4 v10, 0x1

    .line 41
    const-string v11, "getConfigEligibility"

    .line 42
    .line 43
    const-string v12, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 44
    .line 45
    const-string v13, "EligibilityChecker.kt"

    .line 46
    .line 47
    if-eqz v5, :cond_5

    .line 48
    .line 49
    if-eq v5, v10, :cond_4

    .line 50
    .line 51
    if-eq v5, v9, :cond_3

    .line 52
    .line 53
    if-eq v5, v8, :cond_2

    .line 54
    .line 55
    if-ne v5, v7, :cond_1

    .line 56
    .line 57
    iget-object v0, v3, Lsyo;->e:Ljava/lang/String;

    .line 58
    .line 59
    iget-object v1, v3, Lsyo;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast v1, Lxhd;

    .line 62
    .line 63
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    goto/16 :goto_5

    .line 67
    .line 68
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 69
    .line 70
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 71
    .line 72
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    throw v0

    .line 76
    :cond_2
    iget-object v0, v3, Lsyo;->e:Ljava/lang/String;

    .line 77
    .line 78
    iget-object v1, v3, Lsyo;->a:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast v1, Lxhd;

    .line 81
    .line 82
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    goto/16 :goto_6

    .line 86
    .line 87
    :cond_3
    iget-object v0, v3, Lsyo;->a:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast v0, Lesx;

    .line 90
    .line 91
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    const/16 v16, 0x0

    .line 95
    .line 96
    goto/16 :goto_3

    .line 97
    .line 98
    :cond_4
    iget-object v0, v3, Lsyo;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast v0, Lesx;

    .line 101
    .line 102
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_5
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    iget-wide v14, v0, Lesx;->o:J

    .line 110
    .line 111
    invoke-static {}, Lsqy;->a()Z

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    if-nez v2, :cond_6

    .line 116
    .line 117
    sget-object v0, Lsyv;->a:Lxhg;

    .line 118
    .line 119
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    const/16 v1, 0x115

    .line 124
    .line 125
    invoke-interface {v0, v12, v11, v1, v13}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    check-cast v0, Lxhd;

    .line 130
    .line 131
    const-string v1, "Advanced features are disabled in the consolidated SD stack [SD]"

    .line 132
    .line 133
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    sget-object v4, Lkxh;->c:Lkxh;

    .line 137
    .line 138
    return-object v4

    .line 139
    :cond_6
    iget-object v2, v1, Lsyv;->s:Lvet;

    .line 140
    .line 141
    iput-object v0, v3, Lsyo;->a:Ljava/lang/Object;

    .line 142
    .line 143
    iput v10, v3, Lsyo;->d:I

    .line 144
    .line 145
    invoke-virtual {v2, v3}, Lvet;->e(Lacvx;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    if-eq v2, v4, :cond_f

    .line 150
    .line 151
    :goto_1
    move-object/from16 v17, v2

    .line 152
    .line 153
    move-object v2, v0

    .line 154
    move-object/from16 v0, v17

    .line 155
    .line 156
    check-cast v0, Ljava/lang/Boolean;

    .line 157
    .line 158
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 159
    .line 160
    .line 161
    iget-object v0, v1, Lsyv;->m:Lszj;

    .line 162
    .line 163
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 164
    .line 165
    const/16 v10, 0x1d

    .line 166
    .line 167
    if-ge v5, v10, :cond_7

    .line 168
    .line 169
    const/16 v16, 0x0

    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_7
    iget-object v5, v0, Lszj;->b:Landroid/content/pm/PackageManager;

    .line 173
    .line 174
    invoke-static {v5}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/content/pm/PackageManager;)Z

    .line 175
    .line 176
    .line 177
    move-result v10

    .line 178
    sget-object v14, Lszj;->a:Lxhg;

    .line 179
    .line 180
    invoke-virtual {v14}, Lxgw;->b()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v15

    .line 184
    const/16 v8, 0x18

    .line 185
    .line 186
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/PackageStatusChecker"

    .line 187
    .line 188
    const/16 v16, 0x0

    .line 189
    .line 190
    const-string v6, "isPackageSuspended"

    .line 191
    .line 192
    const-string v9, "PackageStatusChecker.kt"

    .line 193
    .line 194
    invoke-interface {v15, v7, v6, v8, v9}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v8

    .line 198
    check-cast v8, Lxhd;

    .line 199
    .line 200
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 201
    .line 202
    .line 203
    move-result-object v15

    .line 204
    move/from16 p1, v10

    .line 205
    .line 206
    const-string v10, "Current package suspended=%s [SD]"

    .line 207
    .line 208
    invoke-interface {v8, v10, v15}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    if-nez p1, :cond_8

    .line 212
    .line 213
    iget-object v0, v0, Lszj;->c:[Ljava/lang/String;

    .line 214
    .line 215
    aget-object v8, v0, v16

    .line 216
    .line 217
    :try_start_0
    invoke-static {v5, v8}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageManager;Ljava/lang/String;)Z

    .line 218
    .line 219
    .line 220
    move-result v0

    .line 221
    if-eqz v0, :cond_9

    .line 222
    .line 223
    invoke-virtual {v14}, Lxgw;->b()Lxhu;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    const/16 v5, 0x1f

    .line 228
    .line 229
    invoke-interface {v0, v7, v6, v5, v9}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    check-cast v0, Lxhd;

    .line 234
    .line 235
    const-string v5, "%s is suspended [SD]"

    .line 236
    .line 237
    invoke-interface {v0, v5, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 238
    .line 239
    .line 240
    :cond_8
    sget-object v0, Lsyv;->a:Lxhg;

    .line 241
    .line 242
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    const/16 v1, 0x11e

    .line 247
    .line 248
    invoke-interface {v0, v12, v11, v1, v13}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    check-cast v0, Lxhd;

    .line 253
    .line 254
    const-string v1, "Dictation is not enabled because the package is suspended [SD]"

    .line 255
    .line 256
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 257
    .line 258
    .line 259
    sget-object v4, Lkxh;->G:Lkxh;

    .line 260
    .line 261
    return-object v4

    .line 262
    :catch_0
    move-exception v0

    .line 263
    sget-object v5, Lszj;->a:Lxhg;

    .line 264
    .line 265
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 266
    .line 267
    .line 268
    move-result-object v5

    .line 269
    check-cast v5, Lxhd;

    .line 270
    .line 271
    invoke-interface {v5, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    const/16 v5, 0x23

    .line 276
    .line 277
    invoke-interface {v0, v7, v6, v5, v9}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    check-cast v0, Lxhd;

    .line 282
    .line 283
    const-string v5, "Failed to check if %s is suspended [SD]"

    .line 284
    .line 285
    invoke-interface {v0, v5, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 286
    .line 287
    .line 288
    :cond_9
    :goto_2
    iput-object v2, v3, Lsyo;->a:Ljava/lang/Object;

    .line 289
    .line 290
    const/4 v5, 0x2

    .line 291
    iput v5, v3, Lsyo;->d:I

    .line 292
    .line 293
    invoke-virtual {v1, v3}, Lsyv;->f(Lacvx;)Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    if-eq v0, v4, :cond_f

    .line 298
    .line 299
    move-object/from16 v17, v2

    .line 300
    .line 301
    move-object v2, v0

    .line 302
    move-object/from16 v0, v17

    .line 303
    .line 304
    :goto_3
    check-cast v2, Lkxh;

    .line 305
    .line 306
    if-eqz v2, :cond_a

    .line 307
    .line 308
    sget-object v5, Lkxh;->b:Lkxh;

    .line 309
    .line 310
    if-eq v2, v5, :cond_a

    .line 311
    .line 312
    move-object v4, v2

    .line 313
    return-object v4

    .line 314
    :cond_a
    sget-object v2, Lesx;->a:Lesx;

    .line 315
    .line 316
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 317
    .line 318
    .line 319
    move-result v0

    .line 320
    if-nez v0, :cond_e

    .line 321
    .line 322
    iget-object v0, v1, Lsyv;->q:Landroid/view/accessibility/AccessibilityManager;

    .line 323
    .line 324
    const/4 v2, -0x1

    .line 325
    invoke-virtual {v0, v2}, Landroid/view/accessibility/AccessibilityManager;->getEnabledAccessibilityServiceList(I)Ljava/util/List;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    const-string v2, "getEnabledAccessibilityServiceList(...)"

    .line 330
    .line 331
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 332
    .line 333
    .line 334
    instance-of v2, v0, Ljava/util/Collection;

    .line 335
    .line 336
    if-eqz v2, :cond_b

    .line 337
    .line 338
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 339
    .line 340
    .line 341
    move-result v2

    .line 342
    if-nez v2, :cond_d

    .line 343
    .line 344
    :cond_b
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 349
    .line 350
    .line 351
    move-result v2

    .line 352
    if-eqz v2, :cond_d

    .line 353
    .line 354
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    check-cast v2, Landroid/accessibilityservice/AccessibilityServiceInfo;

    .line 359
    .line 360
    invoke-virtual {v2}, Landroid/accessibilityservice/AccessibilityServiceInfo;->getId()Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    move-result-object v2

    .line 364
    const-string v5, "getId(...)"

    .line 365
    .line 366
    invoke-static {v2, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    const-string v5, "voiceaccess"

    .line 370
    .line 371
    move/from16 v6, v16

    .line 372
    .line 373
    invoke-static {v2, v5, v6}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 374
    .line 375
    .line 376
    move-result v2

    .line 377
    if-eqz v2, :cond_c

    .line 378
    .line 379
    sget-object v0, Lsyv;->a:Lxhg;

    .line 380
    .line 381
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    const/16 v2, 0x12f

    .line 386
    .line 387
    invoke-interface {v0, v12, v11, v2, v13}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    check-cast v0, Lxhd;

    .line 392
    .line 393
    iput-object v0, v3, Lsyo;->a:Ljava/lang/Object;

    .line 394
    .line 395
    const-string v2, "Dictation is not enabled because Voice Access is active. workprofile=%s [SD]"

    .line 396
    .line 397
    iput-object v2, v3, Lsyo;->e:Ljava/lang/String;

    .line 398
    .line 399
    const/4 v5, 0x4

    .line 400
    iput v5, v3, Lsyo;->d:I

    .line 401
    .line 402
    invoke-virtual {v1, v3}, Lsyv;->k(Lacvx;)Ljava/lang/Object;

    .line 403
    .line 404
    .line 405
    move-result-object v1

    .line 406
    if-eq v1, v4, :cond_f

    .line 407
    .line 408
    move-object/from16 v17, v1

    .line 409
    .line 410
    move-object v1, v0

    .line 411
    move-object v0, v2

    .line 412
    move-object/from16 v2, v17

    .line 413
    .line 414
    :goto_5
    invoke-interface {v1, v0, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 415
    .line 416
    .line 417
    sget-object v4, Lkxh;->F:Lkxh;

    .line 418
    .line 419
    goto :goto_7

    .line 420
    :cond_c
    move/from16 v16, v6

    .line 421
    .line 422
    goto :goto_4

    .line 423
    :cond_d
    sget-object v4, Lkxh;->b:Lkxh;

    .line 424
    .line 425
    goto :goto_7

    .line 426
    :cond_e
    sget-object v0, Lsyv;->a:Lxhg;

    .line 427
    .line 428
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 429
    .line 430
    .line 431
    move-result-object v0

    .line 432
    const/16 v2, 0x126

    .line 433
    .line 434
    invoke-interface {v0, v12, v11, v2, v13}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 435
    .line 436
    .line 437
    move-result-object v0

    .line 438
    check-cast v0, Lxhd;

    .line 439
    .line 440
    iput-object v0, v3, Lsyo;->a:Ljava/lang/Object;

    .line 441
    .line 442
    const-string v2, "Dictation is not enabled because keyboard service is not connected. workprofile=%s [SD]"

    .line 443
    .line 444
    iput-object v2, v3, Lsyo;->e:Ljava/lang/String;

    .line 445
    .line 446
    const/4 v5, 0x3

    .line 447
    iput v5, v3, Lsyo;->d:I

    .line 448
    .line 449
    invoke-virtual {v1, v3}, Lsyv;->k(Lacvx;)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v1

    .line 453
    if-eq v1, v4, :cond_f

    .line 454
    .line 455
    move-object/from16 v17, v1

    .line 456
    .line 457
    move-object v1, v0

    .line 458
    move-object v0, v2

    .line 459
    move-object/from16 v2, v17

    .line 460
    .line 461
    :goto_6
    invoke-interface {v1, v0, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 462
    .line 463
    .line 464
    sget-object v4, Lkxh;->d:Lkxh;

    .line 465
    .line 466
    :cond_f
    :goto_7
    return-object v4
.end method

.method public final h(Lesx;Lacvx;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    instance-of v3, v2, Lsyp;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Lsyp;

    .line 13
    .line 14
    iget v4, v3, Lsyp;->k:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Lsyp;->k:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Lsyp;

    .line 27
    .line 28
    invoke-direct {v3, v0, v2}, Lsyp;-><init>(Lsyv;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object v2, v3, Lsyp;->i:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v7, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v4, v3, Lsyp;->k:I

    .line 36
    .line 37
    const/4 v5, 0x4

    .line 38
    const/4 v8, 0x0

    .line 39
    packed-switch v4, :pswitch_data_0

    .line 40
    .line 41
    .line 42
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw v0

    .line 50
    :pswitch_0
    iget-object v0, v3, Lsyp;->a:Ljava/lang/Object;

    .line 51
    .line 52
    move-object v7, v0

    .line 53
    check-cast v7, Lwze;

    .line 54
    .line 55
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    return-object v7

    .line 59
    :pswitch_1
    iget-object v1, v3, Lsyp;->m:Ljava/util/Locale;

    .line 60
    .line 61
    iget-object v4, v3, Lsyp;->h:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast v4, Ljava/lang/String;

    .line 64
    .line 65
    iget-object v5, v3, Lsyp;->g:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v5, Ljava/util/Iterator;

    .line 68
    .line 69
    iget-object v6, v3, Lsyp;->f:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast v6, Lwza;

    .line 72
    .line 73
    iget-object v9, v3, Lsyp;->e:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast v9, Lwza;

    .line 76
    .line 77
    iget-object v10, v3, Lsyp;->d:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v10, Ljava/util/Map;

    .line 80
    .line 81
    iget-object v11, v3, Lsyp;->c:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast v11, Ljava/util/Map;

    .line 84
    .line 85
    iget-object v12, v3, Lsyp;->b:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast v12, Ljava/util/Locale;

    .line 88
    .line 89
    iget-object v13, v3, Lsyp;->l:Lkxh;

    .line 90
    .line 91
    iget-object v14, v3, Lsyp;->a:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast v14, Lesx;

    .line 94
    .line 95
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    goto/16 :goto_b

    .line 99
    .line 100
    :pswitch_2
    iget-object v1, v3, Lsyp;->d:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v1, Ljava/util/Map;

    .line 103
    .line 104
    iget-object v4, v3, Lsyp;->c:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v4, Ljava/util/Locale;

    .line 107
    .line 108
    iget-object v6, v3, Lsyp;->b:Ljava/lang/Object;

    .line 109
    .line 110
    check-cast v6, Ljava/util/List;

    .line 111
    .line 112
    iget-object v9, v3, Lsyp;->l:Lkxh;

    .line 113
    .line 114
    iget-object v10, v3, Lsyp;->a:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast v10, Lesx;

    .line 117
    .line 118
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    goto/16 :goto_8

    .line 122
    .line 123
    :pswitch_3
    iget-object v1, v3, Lsyp;->h:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast v1, Ljava/util/Locale;

    .line 126
    .line 127
    iget-object v4, v3, Lsyp;->g:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast v4, Ljava/util/Map;

    .line 130
    .line 131
    iget-object v6, v3, Lsyp;->f:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast v6, Ljava/util/Iterator;

    .line 134
    .line 135
    iget-object v9, v3, Lsyp;->e:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast v9, Ljava/util/Map;

    .line 138
    .line 139
    iget-object v10, v3, Lsyp;->d:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast v10, Ljava/util/Locale;

    .line 142
    .line 143
    iget-object v11, v3, Lsyp;->c:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast v11, Ljava/util/List;

    .line 146
    .line 147
    iget-object v12, v3, Lsyp;->b:Ljava/lang/Object;

    .line 148
    .line 149
    check-cast v12, Ljava/util/List;

    .line 150
    .line 151
    iget-object v13, v3, Lsyp;->l:Lkxh;

    .line 152
    .line 153
    iget-object v14, v3, Lsyp;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast v14, Lesx;

    .line 156
    .line 157
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    goto/16 :goto_5

    .line 161
    .line 162
    :pswitch_4
    iget-object v1, v3, Lsyp;->g:Ljava/lang/Object;

    .line 163
    .line 164
    check-cast v1, Ljava/util/Locale;

    .line 165
    .line 166
    iget-object v4, v3, Lsyp;->f:Ljava/lang/Object;

    .line 167
    .line 168
    check-cast v4, Ljava/util/Iterator;

    .line 169
    .line 170
    iget-object v6, v3, Lsyp;->e:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast v6, Ljava/util/Map;

    .line 173
    .line 174
    iget-object v9, v3, Lsyp;->d:Ljava/lang/Object;

    .line 175
    .line 176
    check-cast v9, Ljava/util/Locale;

    .line 177
    .line 178
    iget-object v10, v3, Lsyp;->c:Ljava/lang/Object;

    .line 179
    .line 180
    check-cast v10, Ljava/util/List;

    .line 181
    .line 182
    iget-object v11, v3, Lsyp;->b:Ljava/lang/Object;

    .line 183
    .line 184
    check-cast v11, Ljava/util/List;

    .line 185
    .line 186
    iget-object v12, v3, Lsyp;->l:Lkxh;

    .line 187
    .line 188
    iget-object v13, v3, Lsyp;->a:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast v13, Lesx;

    .line 191
    .line 192
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 193
    .line 194
    .line 195
    move-object v14, v6

    .line 196
    move-object v6, v4

    .line 197
    move-object v4, v14

    .line 198
    move-object v14, v13

    .line 199
    move-object v13, v12

    .line 200
    move-object v12, v11

    .line 201
    move-object v11, v10

    .line 202
    move-object v10, v9

    .line 203
    goto/16 :goto_4

    .line 204
    .line 205
    :pswitch_5
    iget-object v1, v3, Lsyp;->a:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast v1, Lesx;

    .line 208
    .line 209
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 210
    .line 211
    .line 212
    goto :goto_1

    .line 213
    :pswitch_6
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    iput-object v1, v3, Lsyp;->a:Ljava/lang/Object;

    .line 217
    .line 218
    const/4 v2, 0x1

    .line 219
    iput v2, v3, Lsyp;->k:I

    .line 220
    .line 221
    invoke-virtual {v0, v1, v3}, Lsyv;->g(Lesx;Lacvx;)Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    if-eq v2, v7, :cond_d

    .line 226
    .line 227
    :goto_1
    check-cast v2, Lkxh;

    .line 228
    .line 229
    invoke-static {v1}, Lvki;->aT(Lesx;)Ljava/util/List;

    .line 230
    .line 231
    .line 232
    move-result-object v4

    .line 233
    new-instance v6, Ljava/util/ArrayList;

    .line 234
    .line 235
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    .line 236
    .line 237
    .line 238
    move-result v9

    .line 239
    invoke-direct {v6, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 240
    .line 241
    .line 242
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 243
    .line 244
    .line 245
    move-result-object v9

    .line 246
    :goto_2
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 247
    .line 248
    .line 249
    move-result v10

    .line 250
    if-eqz v10, :cond_1

    .line 251
    .line 252
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v10

    .line 256
    check-cast v10, Ljava/lang/String;

    .line 257
    .line 258
    invoke-static {v10}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 259
    .line 260
    .line 261
    move-result-object v10

    .line 262
    invoke-interface {v6, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    goto :goto_2

    .line 266
    :cond_1
    iget-object v9, v0, Lsyv;->t:Lucg;

    .line 267
    .line 268
    invoke-virtual {v9, v1}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 269
    .line 270
    .line 271
    move-result-object v9

    .line 272
    new-instance v10, Ljava/util/LinkedHashMap;

    .line 273
    .line 274
    invoke-direct {v10}, Ljava/util/LinkedHashMap;-><init>()V

    .line 275
    .line 276
    .line 277
    sget-object v11, Lkxh;->b:Lkxh;

    .line 278
    .line 279
    if-ne v2, v11, :cond_8

    .line 280
    .line 281
    sget-object v11, Lsnk;->ah:Lomh;

    .line 282
    .line 283
    invoke-interface {v11}, Lomh;->g()Ljava/lang/Object;

    .line 284
    .line 285
    .line 286
    move-result-object v11

    .line 287
    check-cast v11, Ljava/lang/Boolean;

    .line 288
    .line 289
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 290
    .line 291
    .line 292
    move-result v11

    .line 293
    if-eqz v11, :cond_8

    .line 294
    .line 295
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 296
    .line 297
    .line 298
    move-result-object v11

    .line 299
    move-object/from16 v17, v10

    .line 300
    .line 301
    move-object v10, v1

    .line 302
    move-object/from16 v1, v17

    .line 303
    .line 304
    move-object/from16 v17, v9

    .line 305
    .line 306
    move-object v9, v2

    .line 307
    move-object v2, v4

    .line 308
    move-object/from16 v4, v17

    .line 309
    .line 310
    :goto_3
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 311
    .line 312
    .line 313
    move-result v12

    .line 314
    if-eqz v12, :cond_3

    .line 315
    .line 316
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object v12

    .line 320
    const-string v13, "next(...)"

    .line 321
    .line 322
    invoke-static {v12, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    check-cast v12, Ljava/util/Locale;

    .line 326
    .line 327
    iput-object v10, v3, Lsyp;->a:Ljava/lang/Object;

    .line 328
    .line 329
    iput-object v9, v3, Lsyp;->l:Lkxh;

    .line 330
    .line 331
    iput-object v2, v3, Lsyp;->b:Ljava/lang/Object;

    .line 332
    .line 333
    iput-object v6, v3, Lsyp;->c:Ljava/lang/Object;

    .line 334
    .line 335
    iput-object v4, v3, Lsyp;->d:Ljava/lang/Object;

    .line 336
    .line 337
    iput-object v1, v3, Lsyp;->e:Ljava/lang/Object;

    .line 338
    .line 339
    iput-object v11, v3, Lsyp;->f:Ljava/lang/Object;

    .line 340
    .line 341
    iput-object v12, v3, Lsyp;->g:Ljava/lang/Object;

    .line 342
    .line 343
    iput-object v8, v3, Lsyp;->h:Ljava/lang/Object;

    .line 344
    .line 345
    const/4 v13, 0x2

    .line 346
    iput v13, v3, Lsyp;->k:I

    .line 347
    .line 348
    invoke-virtual {v0, v12, v3}, Lsyv;->c(Ljava/util/Locale;Lacvx;)Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    move-result-object v13

    .line 352
    if-eq v13, v7, :cond_d

    .line 353
    .line 354
    move-object v14, v11

    .line 355
    move-object v11, v6

    .line 356
    move-object v6, v14

    .line 357
    move-object v14, v10

    .line 358
    move-object v10, v4

    .line 359
    move-object v4, v1

    .line 360
    move-object v1, v12

    .line 361
    move-object v12, v2

    .line 362
    move-object v2, v13

    .line 363
    move-object v13, v9

    .line 364
    :goto_4
    check-cast v2, Lkxh;

    .line 365
    .line 366
    sget-object v9, Lkxh;->b:Lkxh;

    .line 367
    .line 368
    if-eq v2, v9, :cond_2

    .line 369
    .line 370
    move-object v9, v13

    .line 371
    move-object v13, v6

    .line 372
    move-object v6, v4

    .line 373
    goto :goto_6

    .line 374
    :cond_2
    iput-object v14, v3, Lsyp;->a:Ljava/lang/Object;

    .line 375
    .line 376
    iput-object v13, v3, Lsyp;->l:Lkxh;

    .line 377
    .line 378
    iput-object v12, v3, Lsyp;->b:Ljava/lang/Object;

    .line 379
    .line 380
    iput-object v11, v3, Lsyp;->c:Ljava/lang/Object;

    .line 381
    .line 382
    iput-object v10, v3, Lsyp;->d:Ljava/lang/Object;

    .line 383
    .line 384
    iput-object v4, v3, Lsyp;->e:Ljava/lang/Object;

    .line 385
    .line 386
    iput-object v6, v3, Lsyp;->f:Ljava/lang/Object;

    .line 387
    .line 388
    iput-object v4, v3, Lsyp;->g:Ljava/lang/Object;

    .line 389
    .line 390
    iput-object v1, v3, Lsyp;->h:Ljava/lang/Object;

    .line 391
    .line 392
    const/4 v2, 0x3

    .line 393
    iput v2, v3, Lsyp;->k:I

    .line 394
    .line 395
    invoke-virtual {v0, v1, v14, v3}, Lsyv;->d(Ljava/util/Locale;Lesx;Lacvx;)Ljava/lang/Object;

    .line 396
    .line 397
    .line 398
    move-result-object v2

    .line 399
    if-eq v2, v7, :cond_d

    .line 400
    .line 401
    move-object v9, v4

    .line 402
    :goto_5
    check-cast v2, Lkxh;

    .line 403
    .line 404
    move-object/from16 v17, v6

    .line 405
    .line 406
    move-object v6, v4

    .line 407
    move-object v4, v9

    .line 408
    move-object v9, v13

    .line 409
    move-object/from16 v13, v17

    .line 410
    .line 411
    :goto_6
    invoke-interface {v6, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-object v1, v4

    .line 415
    move-object v4, v10

    .line 416
    move-object v6, v11

    .line 417
    move-object v2, v12

    .line 418
    move-object v11, v13

    .line 419
    move-object v10, v14

    .line 420
    goto :goto_3

    .line 421
    :cond_3
    new-instance v11, Ljava/util/ArrayList;

    .line 422
    .line 423
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 424
    .line 425
    .line 426
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 427
    .line 428
    .line 429
    move-result-object v6

    .line 430
    :goto_7
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 431
    .line 432
    .line 433
    move-result v12

    .line 434
    if-eqz v12, :cond_5

    .line 435
    .line 436
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v12

    .line 440
    move-object v13, v12

    .line 441
    check-cast v13, Ljava/util/Locale;

    .line 442
    .line 443
    invoke-interface {v1, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 444
    .line 445
    .line 446
    move-result-object v13

    .line 447
    sget-object v14, Lkxh;->b:Lkxh;

    .line 448
    .line 449
    if-ne v13, v14, :cond_4

    .line 450
    .line 451
    invoke-interface {v11, v12}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 452
    .line 453
    .line 454
    :cond_4
    goto :goto_7

    .line 455
    :cond_5
    iget-object v6, v0, Lsyv;->r:Ltfc;

    .line 456
    .line 457
    invoke-virtual {v6, v4, v10}, Ltfc;->b(Ljava/util/Locale;Lesx;)Ljava/util/List;

    .line 458
    .line 459
    .line 460
    move-result-object v6

    .line 461
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 462
    .line 463
    .line 464
    move-result v12

    .line 465
    if-eqz v12, :cond_6

    .line 466
    .line 467
    sget-object v6, Lacup;->a:Lacup;

    .line 468
    .line 469
    move-object/from16 v17, v10

    .line 470
    .line 471
    move-object v10, v1

    .line 472
    move-object/from16 v1, v17

    .line 473
    .line 474
    move-object/from16 v17, v4

    .line 475
    .line 476
    move-object v4, v2

    .line 477
    move-object v2, v9

    .line 478
    move-object/from16 v9, v17

    .line 479
    .line 480
    goto :goto_9

    .line 481
    :cond_6
    iget-object v12, v0, Lsyv;->f:Ltip;

    .line 482
    .line 483
    invoke-virtual {v12, v11, v6}, Ltip;->e(Ljava/util/Collection;Ljava/util/Collection;)Lycb;

    .line 484
    .line 485
    .line 486
    move-result-object v6

    .line 487
    iput-object v10, v3, Lsyp;->a:Ljava/lang/Object;

    .line 488
    .line 489
    iput-object v9, v3, Lsyp;->l:Lkxh;

    .line 490
    .line 491
    iput-object v2, v3, Lsyp;->b:Ljava/lang/Object;

    .line 492
    .line 493
    iput-object v4, v3, Lsyp;->c:Ljava/lang/Object;

    .line 494
    .line 495
    iput-object v1, v3, Lsyp;->d:Ljava/lang/Object;

    .line 496
    .line 497
    iput-object v8, v3, Lsyp;->e:Ljava/lang/Object;

    .line 498
    .line 499
    iput-object v8, v3, Lsyp;->f:Ljava/lang/Object;

    .line 500
    .line 501
    iput-object v8, v3, Lsyp;->g:Ljava/lang/Object;

    .line 502
    .line 503
    iput-object v8, v3, Lsyp;->h:Ljava/lang/Object;

    .line 504
    .line 505
    iput v5, v3, Lsyp;->k:I

    .line 506
    .line 507
    invoke-static {v6, v3}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    move-result-object v6

    .line 511
    if-eq v6, v7, :cond_d

    .line 512
    .line 513
    move-object/from16 v17, v6

    .line 514
    .line 515
    move-object v6, v2

    .line 516
    move-object/from16 v2, v17

    .line 517
    .line 518
    :goto_8
    if-nez v2, :cond_7

    .line 519
    .line 520
    invoke-static {}, Lacyo;->g()V

    .line 521
    .line 522
    .line 523
    :cond_7
    check-cast v2, Ljava/util/Map;

    .line 524
    .line 525
    move-object/from16 v17, v10

    .line 526
    .line 527
    move-object v10, v1

    .line 528
    move-object/from16 v1, v17

    .line 529
    .line 530
    move-object/from16 v17, v6

    .line 531
    .line 532
    move-object v6, v2

    .line 533
    move-object v2, v9

    .line 534
    move-object v9, v4

    .line 535
    move-object/from16 v4, v17

    .line 536
    .line 537
    goto :goto_9

    .line 538
    :cond_8
    sget-object v6, Lacup;->a:Lacup;

    .line 539
    .line 540
    :goto_9
    new-instance v11, Lwza;

    .line 541
    .line 542
    invoke-direct {v11, v5}, Lwza;-><init>(I)V

    .line 543
    .line 544
    .line 545
    new-instance v12, Lwza;

    .line 546
    .line 547
    invoke-direct {v12, v5}, Lwza;-><init>(I)V

    .line 548
    .line 549
    .line 550
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 551
    .line 552
    .line 553
    move-result-object v4

    .line 554
    move-object v15, v2

    .line 555
    move-object v14, v9

    .line 556
    move-object v13, v10

    .line 557
    move-object v9, v4

    .line 558
    move-object v10, v6

    .line 559
    move-object v6, v3

    .line 560
    :goto_a
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 561
    .line 562
    .line 563
    move-result v2

    .line 564
    if-eqz v2, :cond_b

    .line 565
    .line 566
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 567
    .line 568
    .line 569
    move-result-object v2

    .line 570
    check-cast v2, Ljava/lang/String;

    .line 571
    .line 572
    invoke-static {v2}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 573
    .line 574
    .line 575
    move-result-object v3

    .line 576
    const-string v4, "forLanguageTag(...)"

    .line 577
    .line 578
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 579
    .line 580
    .line 581
    sget-object v4, Lkxh;->b:Lkxh;

    .line 582
    .line 583
    if-eq v15, v4, :cond_9

    .line 584
    .line 585
    move-object v4, v15

    .line 586
    goto/16 :goto_c

    .line 587
    .line 588
    :cond_9
    invoke-static {v3, v14}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 589
    .line 590
    .line 591
    move-result v4

    .line 592
    invoke-interface {v13, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 593
    .line 594
    .line 595
    move-result-object v5

    .line 596
    check-cast v5, Lkxh;

    .line 597
    .line 598
    invoke-interface {v10, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    move-result-object v16

    .line 602
    check-cast v16, Lkzh;

    .line 603
    .line 604
    iput-object v1, v6, Lsyp;->a:Ljava/lang/Object;

    .line 605
    .line 606
    iput-object v15, v6, Lsyp;->l:Lkxh;

    .line 607
    .line 608
    iput-object v14, v6, Lsyp;->b:Ljava/lang/Object;

    .line 609
    .line 610
    iput-object v13, v6, Lsyp;->c:Ljava/lang/Object;

    .line 611
    .line 612
    iput-object v10, v6, Lsyp;->d:Ljava/lang/Object;

    .line 613
    .line 614
    iput-object v11, v6, Lsyp;->e:Ljava/lang/Object;

    .line 615
    .line 616
    iput-object v12, v6, Lsyp;->f:Ljava/lang/Object;

    .line 617
    .line 618
    iput-object v9, v6, Lsyp;->g:Ljava/lang/Object;

    .line 619
    .line 620
    iput-object v2, v6, Lsyp;->h:Ljava/lang/Object;

    .line 621
    .line 622
    iput-object v3, v6, Lsyp;->m:Ljava/util/Locale;

    .line 623
    .line 624
    const/4 v8, 0x5

    .line 625
    iput v8, v6, Lsyp;->k:I

    .line 626
    .line 627
    move-object v8, v2

    .line 628
    move-object v2, v3

    .line 629
    move v3, v4

    .line 630
    move-object v4, v5

    .line 631
    move-object/from16 v5, v16

    .line 632
    .line 633
    invoke-virtual/range {v0 .. v6}, Lsyv;->i(Lesx;Ljava/util/Locale;ZLkxh;Lkzh;Lacvx;)Ljava/lang/Object;

    .line 634
    .line 635
    .line 636
    move-result-object v3

    .line 637
    if-eq v3, v7, :cond_d

    .line 638
    .line 639
    move-object v4, v14

    .line 640
    move-object v14, v1

    .line 641
    move-object v1, v2

    .line 642
    move-object v2, v3

    .line 643
    move-object v3, v6

    .line 644
    move-object v6, v12

    .line 645
    move-object v12, v4

    .line 646
    move-object v4, v8

    .line 647
    move-object v5, v9

    .line 648
    move-object v9, v11

    .line 649
    move-object v11, v13

    .line 650
    move-object v13, v15

    .line 651
    :goto_b
    move-object v15, v2

    .line 652
    check-cast v15, Lkxh;

    .line 653
    .line 654
    move-object v2, v3

    .line 655
    move-object v3, v1

    .line 656
    move-object v1, v14

    .line 657
    move-object v14, v12

    .line 658
    move-object v12, v6

    .line 659
    move-object v6, v2

    .line 660
    move-object v2, v4

    .line 661
    move-object v4, v13

    .line 662
    move-object v13, v11

    .line 663
    move-object v11, v9

    .line 664
    move-object v9, v5

    .line 665
    :goto_c
    invoke-virtual {v11, v3, v15}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 666
    .line 667
    .line 668
    iget-object v5, v0, Lsyv;->p:Ljava/util/Set;

    .line 669
    .line 670
    invoke-interface {v5, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 671
    .line 672
    .line 673
    move-result v3

    .line 674
    if-eqz v3, :cond_a

    .line 675
    .line 676
    iget-object v3, v0, Lsyv;->f:Ltip;

    .line 677
    .line 678
    invoke-virtual {v3, v2}, Ltip;->a(Ljava/lang/String;)I

    .line 679
    .line 680
    .line 681
    move-result v3

    .line 682
    new-instance v5, Ljava/lang/Integer;

    .line 683
    .line 684
    invoke-direct {v5, v3}, Ljava/lang/Integer;-><init>(I)V

    .line 685
    .line 686
    .line 687
    invoke-virtual {v12, v2, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 688
    .line 689
    .line 690
    :cond_a
    move-object v15, v4

    .line 691
    goto/16 :goto_a

    .line 692
    .line 693
    :cond_b
    iget-object v2, v0, Lsyv;->x:Llhc;

    .line 694
    .line 695
    invoke-virtual {v12}, Lwza;->k()Lwze;

    .line 696
    .line 697
    .line 698
    move-result-object v3

    .line 699
    new-instance v4, Lexu;

    .line 700
    .line 701
    const/16 v5, 0xf

    .line 702
    .line 703
    invoke-direct {v4, v3, v5}, Lexu;-><init>(Ljava/lang/Object;I)V

    .line 704
    .line 705
    .line 706
    invoke-virtual {v2, v4}, Llhc;->U(Lacxs;)V

    .line 707
    .line 708
    .line 709
    invoke-virtual {v11}, Lwza;->k()Lwze;

    .line 710
    .line 711
    .line 712
    move-result-object v3

    .line 713
    new-instance v4, Lexu;

    .line 714
    .line 715
    const/16 v5, 0x11

    .line 716
    .line 717
    invoke-direct {v4, v3, v5}, Lexu;-><init>(Ljava/lang/Object;I)V

    .line 718
    .line 719
    .line 720
    invoke-virtual {v2, v4}, Llhc;->U(Lacxs;)V

    .line 721
    .line 722
    .line 723
    invoke-static {}, Lsqy;->a()Z

    .line 724
    .line 725
    .line 726
    move-result v2

    .line 727
    if-eqz v2, :cond_c

    .line 728
    .line 729
    iget-object v2, v0, Lsyv;->t:Lucg;

    .line 730
    .line 731
    invoke-virtual {v2, v1}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 732
    .line 733
    .line 734
    move-result-object v2

    .line 735
    iget-object v0, v0, Lsyv;->g:Labso;

    .line 736
    .line 737
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 738
    .line 739
    .line 740
    move-result-object v0

    .line 741
    check-cast v0, Ltef;

    .line 742
    .line 743
    iput-object v3, v6, Lsyp;->a:Ljava/lang/Object;

    .line 744
    .line 745
    const/4 v4, 0x0

    .line 746
    iput-object v4, v6, Lsyp;->l:Lkxh;

    .line 747
    .line 748
    iput-object v4, v6, Lsyp;->b:Ljava/lang/Object;

    .line 749
    .line 750
    iput-object v4, v6, Lsyp;->c:Ljava/lang/Object;

    .line 751
    .line 752
    iput-object v4, v6, Lsyp;->d:Ljava/lang/Object;

    .line 753
    .line 754
    iput-object v4, v6, Lsyp;->e:Ljava/lang/Object;

    .line 755
    .line 756
    iput-object v4, v6, Lsyp;->f:Ljava/lang/Object;

    .line 757
    .line 758
    iput-object v4, v6, Lsyp;->g:Ljava/lang/Object;

    .line 759
    .line 760
    iput-object v4, v6, Lsyp;->h:Ljava/lang/Object;

    .line 761
    .line 762
    iput-object v4, v6, Lsyp;->m:Ljava/util/Locale;

    .line 763
    .line 764
    const/4 v4, 0x6

    .line 765
    iput v4, v6, Lsyp;->k:I

    .line 766
    .line 767
    invoke-interface {v0, v2, v1, v3, v6}, Ltef;->a(Ljava/util/Locale;Lesx;Ljava/util/Map;Lacvx;)Ljava/lang/Object;

    .line 768
    .line 769
    .line 770
    move-result-object v0

    .line 771
    if-eq v0, v7, :cond_d

    .line 772
    .line 773
    :cond_c
    move-object v7, v3

    .line 774
    :cond_d
    return-object v7

    .line 775
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final i(Lesx;Ljava/util/Locale;ZLkxh;Lkzh;Lacvx;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p6

    .line 4
    .line 5
    instance-of v2, v1, Lsyq;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    move-object v2, v1

    .line 10
    check-cast v2, Lsyq;

    .line 11
    .line 12
    iget v3, v2, Lsyq;->f:I

    .line 13
    .line 14
    const/high16 v4, -0x80000000

    .line 15
    .line 16
    and-int v5, v3, v4

    .line 17
    .line 18
    if-eqz v5, :cond_0

    .line 19
    .line 20
    sub-int/2addr v3, v4

    .line 21
    iput v3, v2, Lsyq;->f:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v2, Lsyq;

    .line 25
    .line 26
    invoke-direct {v2, v0, v1}, Lsyq;-><init>(Lsyv;Lacvx;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    move-object v5, v2

    .line 30
    iget-object v1, v5, Lsyq;->d:Ljava/lang/Object;

    .line 31
    .line 32
    sget-object v6, Lacwf;->a:Lacwf;

    .line 33
    .line 34
    iget v2, v5, Lsyq;->f:I

    .line 35
    .line 36
    const/4 v7, 0x5

    .line 37
    const/4 v8, 0x4

    .line 38
    const/4 v9, 0x3

    .line 39
    const/4 v10, 0x2

    .line 40
    const/4 v11, 0x0

    .line 41
    const/4 v12, 0x1

    .line 42
    if-eqz v2, :cond_6

    .line 43
    .line 44
    if-eq v2, v12, :cond_5

    .line 45
    .line 46
    if-eq v2, v10, :cond_4

    .line 47
    .line 48
    if-eq v2, v9, :cond_3

    .line 49
    .line 50
    if-eq v2, v8, :cond_2

    .line 51
    .line 52
    if-ne v2, v7, :cond_1

    .line 53
    .line 54
    iget-object v0, v5, Lsyq;->b:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v0, Ljava/lang/String;

    .line 57
    .line 58
    iget-object v2, v5, Lsyq;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast v2, Lxhd;

    .line 61
    .line 62
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    goto/16 :goto_7

    .line 66
    .line 67
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 68
    .line 69
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 70
    .line 71
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw v0

    .line 75
    :cond_2
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    goto/16 :goto_6

    .line 79
    .line 80
    :cond_3
    iget-object v2, v5, Lsyq;->b:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast v2, Lkxe;

    .line 83
    .line 84
    iget-object v3, v5, Lsyq;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast v3, Ljava/util/Locale;

    .line 87
    .line 88
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    goto/16 :goto_5

    .line 92
    .line 93
    :cond_4
    iget-boolean v2, v5, Lsyq;->c:Z

    .line 94
    .line 95
    iget-object v3, v5, Lsyq;->g:Lkxh;

    .line 96
    .line 97
    iget-object v4, v5, Lsyq;->b:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast v4, Ljava/util/Locale;

    .line 100
    .line 101
    iget-object v10, v5, Lsyq;->a:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast v10, Lesx;

    .line 104
    .line 105
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    goto :goto_3

    .line 109
    :cond_5
    iget-boolean v2, v5, Lsyq;->c:Z

    .line 110
    .line 111
    iget-object v3, v5, Lsyq;->b:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast v3, Ljava/util/Locale;

    .line 114
    .line 115
    iget-object v4, v5, Lsyq;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast v4, Lesx;

    .line 118
    .line 119
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    move v13, v2

    .line 123
    goto :goto_1

    .line 124
    :cond_6
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    move-object/from16 v1, p1

    .line 128
    .line 129
    iput-object v1, v5, Lsyq;->a:Ljava/lang/Object;

    .line 130
    .line 131
    move-object/from16 v2, p2

    .line 132
    .line 133
    iput-object v2, v5, Lsyq;->b:Ljava/lang/Object;

    .line 134
    .line 135
    move/from16 v13, p3

    .line 136
    .line 137
    iput-boolean v13, v5, Lsyq;->c:Z

    .line 138
    .line 139
    iput v12, v5, Lsyq;->f:I

    .line 140
    .line 141
    move-object/from16 v3, p4

    .line 142
    .line 143
    move-object/from16 v4, p5

    .line 144
    .line 145
    invoke-virtual/range {v0 .. v5}, Lsyv;->e(Lesx;Ljava/util/Locale;Lkxh;Lkzh;Lacvx;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    if-eq v3, v6, :cond_10

    .line 150
    .line 151
    move-object/from16 v4, p1

    .line 152
    .line 153
    move-object v1, v3

    .line 154
    move-object/from16 v3, p2

    .line 155
    .line 156
    :goto_1
    check-cast v1, Lkxh;

    .line 157
    .line 158
    iput-object v4, v5, Lsyq;->a:Ljava/lang/Object;

    .line 159
    .line 160
    iput-object v3, v5, Lsyq;->b:Ljava/lang/Object;

    .line 161
    .line 162
    iput-object v1, v5, Lsyq;->g:Lkxh;

    .line 163
    .line 164
    iput-boolean v13, v5, Lsyq;->c:Z

    .line 165
    .line 166
    iput v10, v5, Lsyq;->f:I

    .line 167
    .line 168
    iget-object v2, v0, Lsyv;->v:Lucg;

    .line 169
    .line 170
    sget-object v10, Lsnk;->M:Lomh;

    .line 171
    .line 172
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v10

    .line 176
    const-string v14, "getValue(...)"

    .line 177
    .line 178
    invoke-static {v10, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    check-cast v10, Ljava/lang/Boolean;

    .line 182
    .line 183
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    .line 184
    .line 185
    .line 186
    move-result v10

    .line 187
    invoke-virtual {v2, v10}, Lucg;->B(Z)I

    .line 188
    .line 189
    .line 190
    move-result v2

    .line 191
    if-ne v2, v12, :cond_7

    .line 192
    .line 193
    sget-object v2, Lkxh;->b:Lkxh;

    .line 194
    .line 195
    goto :goto_2

    .line 196
    :cond_7
    sget-object v2, Lkxh;->a:Lkxh;

    .line 197
    .line 198
    :goto_2
    if-eq v2, v6, :cond_10

    .line 199
    .line 200
    move-object v10, v4

    .line 201
    move-object v4, v3

    .line 202
    move-object v3, v1

    .line 203
    move-object v1, v2

    .line 204
    move v2, v13

    .line 205
    :goto_3
    check-cast v1, Lkxh;

    .line 206
    .line 207
    if-nez v3, :cond_8

    .line 208
    .line 209
    const-string v12, "sbgEligibility"

    .line 210
    .line 211
    invoke-static {v12}, Lacyo;->i(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    :cond_8
    if-nez v1, :cond_9

    .line 215
    .line 216
    const-string v12, "s3Eligibility"

    .line 217
    .line 218
    invoke-static {v12}, Lacyo;->i(Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    :cond_9
    sget-object v12, Lkxh;->b:Lkxh;

    .line 222
    .line 223
    if-ne v3, v12, :cond_a

    .line 224
    .line 225
    sget-object v1, Lkxe;->f:Lkxe;

    .line 226
    .line 227
    goto :goto_4

    .line 228
    :cond_a
    sget-object v13, Lsyi;->a:Lxhg;

    .line 229
    .line 230
    invoke-virtual {v13}, Lxgw;->b()Lxhu;

    .line 231
    .line 232
    .line 233
    move-result-object v13

    .line 234
    const/16 v14, 0x1c

    .line 235
    .line 236
    const-string v15, "AsrProviderSelector.kt"

    .line 237
    .line 238
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/AsrProviderSelector"

    .line 239
    .line 240
    const-string v8, "selectProvider"

    .line 241
    .line 242
    invoke-interface {v13, v7, v8, v14, v15}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 243
    .line 244
    .line 245
    move-result-object v7

    .line 246
    check-cast v7, Lxhd;

    .line 247
    .line 248
    const-string v8, "SBG path failed. Reason: %s. Trying S3 path. [SD]"

    .line 249
    .line 250
    invoke-interface {v7, v8, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 251
    .line 252
    .line 253
    if-ne v1, v12, :cond_b

    .line 254
    .line 255
    sget-object v1, Lkxe;->e:Lkxe;

    .line 256
    .line 257
    goto :goto_4

    .line 258
    :cond_b
    sget-object v1, Lkxe;->a:Lkxe;

    .line 259
    .line 260
    :goto_4
    if-eqz v2, :cond_c

    .line 261
    .line 262
    iget-object v2, v0, Lsyv;->j:Ltjc;

    .line 263
    .line 264
    sget-object v7, Ltjc;->a:Lxhg;

    .line 265
    .line 266
    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    .line 267
    .line 268
    .line 269
    move-result-object v7

    .line 270
    check-cast v7, Lxhd;

    .line 271
    .line 272
    const/16 v8, 0x68

    .line 273
    .line 274
    const-string v12, "AsrProviderChoice.java"

    .line 275
    .line 276
    const-string v13, "com/google/android/libraries/inputmethod/voice/smartdictation/service/shared/AsrProviderChoice"

    .line 277
    .line 278
    const-string v14, "setChosenProvider"

    .line 279
    .line 280
    invoke-interface {v7, v13, v14, v8, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 281
    .line 282
    .line 283
    move-result-object v7

    .line 284
    check-cast v7, Lxhd;

    .line 285
    .line 286
    const-string v8, "Setting chosen ASR provider to: %s [SD]"

    .line 287
    .line 288
    invoke-interface {v7, v8, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 289
    .line 290
    .line 291
    iget-object v2, v2, Ltjc;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 292
    .line 293
    invoke-virtual {v2, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 294
    .line 295
    .line 296
    :cond_c
    sget-object v2, Lkxe;->a:Lkxe;

    .line 297
    .line 298
    if-ne v1, v2, :cond_d

    .line 299
    .line 300
    move-object v6, v3

    .line 301
    goto :goto_8

    .line 302
    :cond_d
    iput-object v4, v5, Lsyq;->a:Ljava/lang/Object;

    .line 303
    .line 304
    iput-object v1, v5, Lsyq;->b:Ljava/lang/Object;

    .line 305
    .line 306
    iput-object v11, v5, Lsyq;->g:Lkxh;

    .line 307
    .line 308
    iput v9, v5, Lsyq;->f:I

    .line 309
    .line 310
    invoke-virtual {v0, v10, v5}, Lsyv;->b(Lesx;Lacvx;)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v2

    .line 314
    if-eq v2, v6, :cond_10

    .line 315
    .line 316
    move-object v3, v2

    .line 317
    move-object v2, v1

    .line 318
    move-object v1, v3

    .line 319
    move-object v3, v4

    .line 320
    :goto_5
    check-cast v1, Lkxh;

    .line 321
    .line 322
    sget-object v4, Lkxh;->b:Lkxh;

    .line 323
    .line 324
    if-eq v1, v4, :cond_e

    .line 325
    .line 326
    move-object v6, v1

    .line 327
    goto :goto_8

    .line 328
    :cond_e
    sget-object v1, Lkxe;->f:Lkxe;

    .line 329
    .line 330
    if-ne v2, v1, :cond_f

    .line 331
    .line 332
    iput-object v11, v5, Lsyq;->a:Ljava/lang/Object;

    .line 333
    .line 334
    iput-object v11, v5, Lsyq;->b:Ljava/lang/Object;

    .line 335
    .line 336
    const/4 v1, 0x4

    .line 337
    iput v1, v5, Lsyq;->f:I

    .line 338
    .line 339
    invoke-virtual {v0, v3, v5}, Lsyv;->l(Ljava/util/Locale;Lacvx;)Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v1

    .line 343
    if-eq v1, v6, :cond_10

    .line 344
    .line 345
    :cond_f
    :goto_6
    sget-object v1, Lsyv;->a:Lxhg;

    .line 346
    .line 347
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object v1

    .line 351
    const/16 v2, 0x162

    .line 352
    .line 353
    const-string v3, "EligibilityChecker.kt"

    .line 354
    .line 355
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 356
    .line 357
    const-string v7, "getDictationConfigEligibilityForLocale"

    .line 358
    .line 359
    invoke-interface {v1, v4, v7, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 360
    .line 361
    .line 362
    move-result-object v1

    .line 363
    move-object v2, v1

    .line 364
    check-cast v2, Lxhd;

    .line 365
    .line 366
    iput-object v2, v5, Lsyq;->a:Ljava/lang/Object;

    .line 367
    .line 368
    const-string v1, "Dictation is enabled. workprofile=%s [SD]"

    .line 369
    .line 370
    iput-object v1, v5, Lsyq;->b:Ljava/lang/Object;

    .line 371
    .line 372
    const/4 v3, 0x5

    .line 373
    iput v3, v5, Lsyq;->f:I

    .line 374
    .line 375
    invoke-virtual {v0, v5}, Lsyv;->k(Lacvx;)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v0

    .line 379
    if-eq v0, v6, :cond_10

    .line 380
    .line 381
    move-object/from16 v16, v1

    .line 382
    .line 383
    move-object v1, v0

    .line 384
    move-object/from16 v0, v16

    .line 385
    .line 386
    :goto_7
    invoke-interface {v2, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 387
    .line 388
    .line 389
    sget-object v6, Lkxh;->b:Lkxh;

    .line 390
    .line 391
    :cond_10
    :goto_8
    return-object v6
.end method

.method public final j(Lesx;Lacvx;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    instance-of v2, v1, Lsyr;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    move-object v2, v1

    .line 10
    check-cast v2, Lsyr;

    .line 11
    .line 12
    iget v3, v2, Lsyr;->e:I

    .line 13
    .line 14
    const/high16 v4, -0x80000000

    .line 15
    .line 16
    and-int v5, v3, v4

    .line 17
    .line 18
    if-eqz v5, :cond_0

    .line 19
    .line 20
    sub-int/2addr v3, v4

    .line 21
    iput v3, v2, Lsyr;->e:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v2, Lsyr;

    .line 25
    .line 26
    invoke-direct {v2, v0, v1}, Lsyr;-><init>(Lsyv;Lacvx;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    iget-object v1, v2, Lsyr;->c:Ljava/lang/Object;

    .line 30
    .line 31
    sget-object v3, Lacwf;->a:Lacwf;

    .line 32
    .line 33
    iget v4, v2, Lsyr;->e:I

    .line 34
    .line 35
    const-string v5, "getEligibilityMessageV2"

    .line 36
    .line 37
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 38
    .line 39
    const/4 v7, 0x2

    .line 40
    const/4 v8, 0x0

    .line 41
    const/4 v9, 0x3

    .line 42
    const/4 v10, 0x0

    .line 43
    const/4 v11, 0x1

    .line 44
    const-string v12, "EligibilityChecker.kt"

    .line 45
    .line 46
    if-eqz v4, :cond_4

    .line 47
    .line 48
    if-eq v4, v11, :cond_3

    .line 49
    .line 50
    if-eq v4, v7, :cond_2

    .line 51
    .line 52
    if-ne v4, v9, :cond_1

    .line 53
    .line 54
    iget-object v3, v2, Lsyr;->h:Ljava/util/Locale;

    .line 55
    .line 56
    iget-object v4, v2, Lsyr;->g:Ljava/lang/String;

    .line 57
    .line 58
    iget-object v13, v2, Lsyr;->b:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v14, v2, Lsyr;->a:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object v2, v2, Lsyr;->f:Lesx;

    .line 63
    .line 64
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    goto/16 :goto_4

    .line 68
    .line 69
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 70
    .line 71
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 72
    .line 73
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    throw v0

    .line 77
    :cond_2
    iget-object v4, v2, Lsyr;->f:Lesx;

    .line 78
    .line 79
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    goto :goto_3

    .line 83
    :cond_3
    iget-object v4, v2, Lsyr;->f:Lesx;

    .line 84
    .line 85
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_4
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    invoke-static {}, Lsqy;->a()Z

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    if-eqz v1, :cond_5

    .line 97
    .line 98
    iget-object v1, v0, Lsyv;->k:Labso;

    .line 99
    .line 100
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    check-cast v1, Ltkw;

    .line 105
    .line 106
    move-object/from16 v4, p1

    .line 107
    .line 108
    iput-object v4, v2, Lsyr;->f:Lesx;

    .line 109
    .line 110
    iput v11, v2, Lsyr;->e:I

    .line 111
    .line 112
    invoke-virtual {v1, v2}, Ltkw;->a(Lacvx;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    if-eq v1, v3, :cond_3e

    .line 117
    .line 118
    :goto_1
    iget-object v1, v0, Lsyv;->o:Ladci;

    .line 119
    .line 120
    new-instance v13, Lsys;

    .line 121
    .line 122
    invoke-direct {v13, v0, v8, v10}, Lsys;-><init>(Lsyv;Lacvx;I)V

    .line 123
    .line 124
    .line 125
    invoke-static {v1, v8, v10, v13, v9}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 126
    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_5
    move-object/from16 v4, p1

    .line 130
    .line 131
    :goto_2
    iput-object v4, v2, Lsyr;->f:Lesx;

    .line 132
    .line 133
    iput v7, v2, Lsyr;->e:I

    .line 134
    .line 135
    invoke-virtual {v0, v4, v2}, Lsyv;->h(Lesx;Lacvx;)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    if-eq v1, v3, :cond_3e

    .line 140
    .line 141
    :goto_3
    iget-object v13, v0, Lsyv;->t:Lucg;

    .line 142
    .line 143
    move-object v14, v1

    .line 144
    check-cast v14, Ljava/util/Map;

    .line 145
    .line 146
    invoke-virtual {v13, v4}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 147
    .line 148
    .line 149
    move-result-object v1

    .line 150
    invoke-interface {v14, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v1

    .line 154
    check-cast v1, Lkxh;

    .line 155
    .line 156
    if-nez v1, :cond_6

    .line 157
    .line 158
    sget-object v1, Lsyv;->a:Lxhg;

    .line 159
    .line 160
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object v1

    .line 164
    const/16 v15, 0x7a

    .line 165
    .line 166
    invoke-interface {v1, v6, v5, v15, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    check-cast v1, Lxhd;

    .line 171
    .line 172
    invoke-virtual {v13, v4}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 173
    .line 174
    .line 175
    move-result-object v13

    .line 176
    iput-object v4, v2, Lsyr;->f:Lesx;

    .line 177
    .line 178
    iput-object v14, v2, Lsyr;->a:Ljava/lang/Object;

    .line 179
    .line 180
    iput-object v1, v2, Lsyr;->b:Ljava/lang/Object;

    .line 181
    .line 182
    const-string v15, "No eligibility value for dictation locale: %s. workprofile=%s [SD]"

    .line 183
    .line 184
    iput-object v15, v2, Lsyr;->g:Ljava/lang/String;

    .line 185
    .line 186
    iput-object v13, v2, Lsyr;->h:Ljava/util/Locale;

    .line 187
    .line 188
    iput v9, v2, Lsyr;->e:I

    .line 189
    .line 190
    invoke-virtual {v0, v2}, Lsyv;->k(Lacvx;)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    if-eq v2, v3, :cond_3e

    .line 195
    .line 196
    move-object v3, v13

    .line 197
    move-object v13, v1

    .line 198
    move-object v1, v2

    .line 199
    move-object v2, v4

    .line 200
    move-object v4, v15

    .line 201
    :goto_4
    invoke-interface {v13, v4, v3, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    sget-object v1, Lkxh;->a:Lkxh;

    .line 205
    .line 206
    move-object v4, v2

    .line 207
    :cond_6
    iget-object v2, v0, Lsyv;->s:Lvet;

    .line 208
    .line 209
    invoke-virtual {v2}, Lvet;->f()Z

    .line 210
    .line 211
    .line 212
    move-result v2

    .line 213
    invoke-static {v4, v2, v10}, Lsyz;->b(Lesx;ZZ)Lkxh;

    .line 214
    .line 215
    .line 216
    move-result-object v2

    .line 217
    sget-object v3, Lkxh;->b:Lkxh;

    .line 218
    .line 219
    if-ne v1, v3, :cond_7

    .line 220
    .line 221
    move-object v1, v2

    .line 222
    :cond_7
    if-ne v1, v3, :cond_8

    .line 223
    .line 224
    iget-boolean v13, v4, Lesx;->H:Z

    .line 225
    .line 226
    if-nez v13, :cond_8

    .line 227
    .line 228
    invoke-static {}, Lsye;->a()Z

    .line 229
    .line 230
    .line 231
    move-result v13

    .line 232
    if-nez v13, :cond_8

    .line 233
    .line 234
    sget-object v1, Lsyv;->a:Lxhg;

    .line 235
    .line 236
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 237
    .line 238
    .line 239
    move-result-object v1

    .line 240
    const/16 v13, 0x94

    .line 241
    .line 242
    invoke-interface {v1, v6, v5, v13, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 243
    .line 244
    .line 245
    move-result-object v1

    .line 246
    check-cast v1, Lxhd;

    .line 247
    .line 248
    const-string v5, "Dictation is not enabled because native split is not loaded. [SD]"

    .line 249
    .line 250
    invoke-interface {v1, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    sget-object v1, Lkxh;->Q:Lkxh;

    .line 254
    .line 255
    :cond_8
    if-ne v1, v3, :cond_9

    .line 256
    .line 257
    iget-object v3, v0, Lsyv;->l:Labso;

    .line 258
    .line 259
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object v3

    .line 263
    check-cast v3, Lsov;

    .line 264
    .line 265
    invoke-interface {v3}, Lsov;->d()V

    .line 266
    .line 267
    .line 268
    :cond_9
    iget-object v3, v0, Lsyv;->t:Lucg;

    .line 269
    .line 270
    if-nez v4, :cond_a

    .line 271
    .line 272
    const-string v5, "configurationData"

    .line 273
    .line 274
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    :cond_a
    iget-object v5, v4, Lesx;->A:Ljava/lang/String;

    .line 278
    .line 279
    const-string v6, "getUiLanguageTag(...)"

    .line 280
    .line 281
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 282
    .line 283
    .line 284
    invoke-static {v5}, Lacyo;->am(Ljava/lang/CharSequence;)Z

    .line 285
    .line 286
    .line 287
    move-result v5

    .line 288
    if-eqz v5, :cond_b

    .line 289
    .line 290
    invoke-virtual {v3}, Lucg;->j()Ljava/util/Locale;

    .line 291
    .line 292
    .line 293
    move-result-object v3

    .line 294
    goto :goto_5

    .line 295
    :cond_b
    iget-object v3, v4, Lesx;->A:Ljava/lang/String;

    .line 296
    .line 297
    invoke-static {v3}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 298
    .line 299
    .line 300
    move-result-object v3

    .line 301
    if-nez v3, :cond_c

    .line 302
    .line 303
    invoke-static {}, Lacyo;->g()V

    .line 304
    .line 305
    .line 306
    :cond_c
    :goto_5
    iget-object v5, v0, Lsyv;->w:Llhc;

    .line 307
    .line 308
    iget-object v5, v5, Llhc;->a:Ljava/lang/Object;

    .line 309
    .line 310
    check-cast v5, Lvpu;

    .line 311
    .line 312
    iget-object v6, v5, Lvpu;->a:Ljava/lang/Object;

    .line 313
    .line 314
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 315
    .line 316
    .line 317
    move-result-object v6

    .line 318
    check-cast v6, Luci;

    .line 319
    .line 320
    iget-object v12, v5, Lvpu;->b:Ljava/lang/Object;

    .line 321
    .line 322
    invoke-interface {v12}, Labug;->get()Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v12

    .line 326
    check-cast v12, Ltfc;

    .line 327
    .line 328
    iget-object v13, v5, Lvpu;->c:Ljava/lang/Object;

    .line 329
    .line 330
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    move-result-object v13

    .line 334
    check-cast v13, Ltkw;

    .line 335
    .line 336
    iget-object v5, v5, Lvpu;->d:Ljava/lang/Object;

    .line 337
    .line 338
    sget-object v5, Ltbn;->a:Lwze;

    .line 339
    .line 340
    sget-object v5, Lsyy;->a:Ljava/util/Set;

    .line 341
    .line 342
    if-nez v6, :cond_d

    .line 343
    .line 344
    const-string v5, "localizationManager"

    .line 345
    .line 346
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    :cond_d
    if-nez v12, :cond_e

    .line 350
    .line 351
    const-string v5, "multilangConditionManager"

    .line 352
    .line 353
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 354
    .line 355
    .line 356
    :cond_e
    if-nez v13, :cond_f

    .line 357
    .line 358
    const-string v5, "multilangDictationUsageTracker"

    .line 359
    .line 360
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    :cond_f
    const-string v5, "eligibility"

    .line 364
    .line 365
    if-nez v1, :cond_10

    .line 366
    .line 367
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    :cond_10
    if-nez v14, :cond_11

    .line 371
    .line 372
    const-string v15, "configEligibilityByLocale"

    .line 373
    .line 374
    invoke-static {v15}, Lacyo;->i(Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    :cond_11
    const-string v15, "uiLocale"

    .line 378
    .line 379
    if-nez v3, :cond_12

    .line 380
    .line 381
    invoke-static {v15}, Lacyo;->i(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    :cond_12
    const-string v16, "keyboardConfig"

    .line 385
    .line 386
    if-nez v4, :cond_13

    .line 387
    .line 388
    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    :cond_13
    sget-object v17, Lkxj;->a:Lkxj;

    .line 392
    .line 393
    invoke-virtual/range {v17 .. v17}, Laaxe;->n()Laawz;

    .line 394
    .line 395
    .line 396
    move-result-object v17

    .line 397
    invoke-static/range {v17 .. v17}, Lktq;->i(Laawz;)Llhc;

    .line 398
    .line 399
    .line 400
    move-result-object v8

    .line 401
    iget-object v10, v4, Lesx;->c:Laaxu;

    .line 402
    .line 403
    const-string v7, "getMultilingualLocalesList(...)"

    .line 404
    .line 405
    invoke-static {v10, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 406
    .line 407
    .line 408
    new-instance v7, Ljava/util/ArrayList;

    .line 409
    .line 410
    const/16 v9, 0xa

    .line 411
    .line 412
    invoke-static {v10, v9}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 413
    .line 414
    .line 415
    move-result v11

    .line 416
    invoke-direct {v7, v11}, Ljava/util/ArrayList;-><init>(I)V

    .line 417
    .line 418
    .line 419
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 420
    .line 421
    .line 422
    move-result-object v10

    .line 423
    :goto_6
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 424
    .line 425
    .line 426
    move-result v11

    .line 427
    if-eqz v11, :cond_14

    .line 428
    .line 429
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object v11

    .line 433
    check-cast v11, Ljava/lang/String;

    .line 434
    .line 435
    invoke-static {v11}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 436
    .line 437
    .line 438
    move-result-object v11

    .line 439
    invoke-interface {v7, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 440
    .line 441
    .line 442
    goto :goto_6

    .line 443
    :cond_14
    iget-object v10, v4, Lesx;->d:Laaxu;

    .line 444
    .line 445
    const-string v11, "getAllLocalesList(...)"

    .line 446
    .line 447
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 448
    .line 449
    .line 450
    new-instance v11, Ljava/util/ArrayList;

    .line 451
    .line 452
    move-object/from16 p1, v2

    .line 453
    .line 454
    invoke-static {v10, v9}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 455
    .line 456
    .line 457
    move-result v2

    .line 458
    invoke-direct {v11, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 459
    .line 460
    .line 461
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 462
    .line 463
    .line 464
    move-result-object v2

    .line 465
    :goto_7
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 466
    .line 467
    .line 468
    move-result v10

    .line 469
    if-eqz v10, :cond_15

    .line 470
    .line 471
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object v10

    .line 475
    check-cast v10, Ljava/lang/String;

    .line 476
    .line 477
    invoke-static {v10}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 478
    .line 479
    .line 480
    move-result-object v10

    .line 481
    invoke-interface {v11, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 482
    .line 483
    .line 484
    goto :goto_7

    .line 485
    :cond_15
    iget-object v2, v13, Ltkw;->b:Ljava/util/Set;

    .line 486
    .line 487
    new-instance v10, Ljava/util/LinkedHashSet;

    .line 488
    .line 489
    invoke-direct {v10}, Ljava/util/LinkedHashSet;-><init>()V

    .line 490
    .line 491
    .line 492
    invoke-static {v10, v7}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 493
    .line 494
    .line 495
    invoke-static {v2, v11}, Lzws;->bh(Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 496
    .line 497
    .line 498
    move-result-object v2

    .line 499
    invoke-static {v10, v2}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 500
    .line 501
    .line 502
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 503
    .line 504
    invoke-direct {v2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 505
    .line 506
    .line 507
    invoke-interface {v14}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 508
    .line 509
    .line 510
    move-result-object v7

    .line 511
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 512
    .line 513
    .line 514
    move-result-object v7

    .line 515
    :goto_8
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 516
    .line 517
    .line 518
    move-result v11

    .line 519
    if-eqz v11, :cond_17

    .line 520
    .line 521
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 522
    .line 523
    .line 524
    move-result-object v11

    .line 525
    check-cast v11, Ljava/util/Map$Entry;

    .line 526
    .line 527
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 528
    .line 529
    .line 530
    move-result-object v13

    .line 531
    check-cast v13, Lkxh;

    .line 532
    .line 533
    sget-object v9, Lsyy;->c:Ljava/util/Set;

    .line 534
    .line 535
    invoke-interface {v9, v13}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 536
    .line 537
    .line 538
    move-result v9

    .line 539
    if-eqz v9, :cond_16

    .line 540
    .line 541
    invoke-interface {v11}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 542
    .line 543
    .line 544
    move-result-object v9

    .line 545
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 546
    .line 547
    .line 548
    move-result-object v11

    .line 549
    invoke-virtual {v2, v9, v11}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    :cond_16
    goto :goto_8

    .line 553
    :cond_17
    new-instance v7, Ljava/util/LinkedHashMap;

    .line 554
    .line 555
    invoke-direct {v7}, Ljava/util/LinkedHashMap;-><init>()V

    .line 556
    .line 557
    .line 558
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 559
    .line 560
    .line 561
    move-result-object v2

    .line 562
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 563
    .line 564
    .line 565
    move-result-object v2

    .line 566
    :goto_9
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 567
    .line 568
    .line 569
    move-result v9

    .line 570
    if-eqz v9, :cond_19

    .line 571
    .line 572
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 573
    .line 574
    .line 575
    move-result-object v9

    .line 576
    check-cast v9, Ljava/util/Map$Entry;

    .line 577
    .line 578
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 579
    .line 580
    .line 581
    move-result-object v11

    .line 582
    check-cast v11, Ljava/util/Locale;

    .line 583
    .line 584
    invoke-interface {v10, v11}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 585
    .line 586
    .line 587
    move-result v11

    .line 588
    if-eqz v11, :cond_18

    .line 589
    .line 590
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 591
    .line 592
    .line 593
    move-result-object v11

    .line 594
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 595
    .line 596
    .line 597
    move-result-object v9

    .line 598
    invoke-virtual {v7, v11, v9}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    :cond_18
    goto :goto_9

    .line 602
    :cond_19
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 603
    .line 604
    invoke-interface {v7}, Ljava/util/Map;->size()I

    .line 605
    .line 606
    .line 607
    move-result v9

    .line 608
    invoke-static {v9}, Lzws;->Y(I)I

    .line 609
    .line 610
    .line 611
    move-result v9

    .line 612
    invoke-direct {v2, v9}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 613
    .line 614
    .line 615
    invoke-interface {v7}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 616
    .line 617
    .line 618
    move-result-object v7

    .line 619
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 620
    .line 621
    .line 622
    move-result-object v7

    .line 623
    :goto_a
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 624
    .line 625
    .line 626
    move-result v9

    .line 627
    if-eqz v9, :cond_1a

    .line 628
    .line 629
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 630
    .line 631
    .line 632
    move-result-object v9

    .line 633
    check-cast v9, Ljava/util/Map$Entry;

    .line 634
    .line 635
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 636
    .line 637
    .line 638
    move-result-object v10

    .line 639
    check-cast v10, Ljava/util/Locale;

    .line 640
    .line 641
    invoke-virtual {v10}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 642
    .line 643
    .line 644
    move-result-object v10

    .line 645
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 646
    .line 647
    .line 648
    move-result-object v9

    .line 649
    invoke-interface {v2, v10, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    goto :goto_a

    .line 653
    :cond_1a
    invoke-interface {v2}, Ljava/util/Map;->size()I

    .line 654
    .line 655
    .line 656
    move-result v2

    .line 657
    const/4 v7, 0x4

    .line 658
    const-string v9, ""

    .line 659
    .line 660
    if-nez v2, :cond_1b

    .line 661
    .line 662
    new-instance v2, Lsyx;

    .line 663
    .line 664
    invoke-direct {v2, v7, v9}, Lsyx;-><init>(ILjava/lang/String;)V

    .line 665
    .line 666
    .line 667
    goto :goto_b

    .line 668
    :cond_1b
    const/4 v10, 0x1

    .line 669
    if-ne v2, v10, :cond_1d

    .line 670
    .line 671
    sget-object v2, Lsnk;->o:Lomh;

    .line 672
    .line 673
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 674
    .line 675
    .line 676
    move-result-object v2

    .line 677
    check-cast v2, Ljava/lang/Boolean;

    .line 678
    .line 679
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 680
    .line 681
    .line 682
    move-result v2

    .line 683
    if-eqz v2, :cond_1c

    .line 684
    .line 685
    new-instance v2, Lsyx;

    .line 686
    .line 687
    invoke-direct {v2, v7, v9}, Lsyx;-><init>(ILjava/lang/String;)V

    .line 688
    .line 689
    .line 690
    goto :goto_b

    .line 691
    :cond_1c
    new-instance v2, Lsyx;

    .line 692
    .line 693
    const v10, 0x7f140112

    .line 694
    .line 695
    .line 696
    invoke-static {v3, v10, v6}, Lsyy;->a(Ljava/util/Locale;ILuci;)Ljava/lang/String;

    .line 697
    .line 698
    .line 699
    move-result-object v10

    .line 700
    invoke-direct {v2, v7, v10}, Lsyx;-><init>(ILjava/lang/String;)V

    .line 701
    .line 702
    .line 703
    goto :goto_b

    .line 704
    :cond_1d
    new-instance v2, Lsyx;

    .line 705
    .line 706
    const/4 v7, 0x3

    .line 707
    invoke-direct {v2, v7, v9}, Lsyx;-><init>(ILjava/lang/String;)V

    .line 708
    .line 709
    .line 710
    :goto_b
    invoke-virtual {v8, v1}, Llhc;->f(Lkxh;)V

    .line 711
    .line 712
    .line 713
    iget-object v7, v8, Llhc;->a:Ljava/lang/Object;

    .line 714
    .line 715
    check-cast v7, Laawz;

    .line 716
    .line 717
    invoke-virtual {v7}, Laawz;->O()V

    .line 718
    .line 719
    .line 720
    iget-object v10, v7, Laawz;->b:Laaxe;

    .line 721
    .line 722
    check-cast v10, Lkxj;

    .line 723
    .line 724
    invoke-virtual/range {p1 .. p1}, Lkxh;->a()I

    .line 725
    .line 726
    .line 727
    move-result v11

    .line 728
    iput v11, v10, Lkxj;->d:I

    .line 729
    .line 730
    invoke-interface {v14}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 731
    .line 732
    .line 733
    move-result-object v10

    .line 734
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 735
    .line 736
    .line 737
    move-result-object v10

    .line 738
    :goto_c
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 739
    .line 740
    .line 741
    move-result v11

    .line 742
    if-eqz v11, :cond_1e

    .line 743
    .line 744
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 745
    .line 746
    .line 747
    move-result-object v11

    .line 748
    check-cast v11, Ljava/util/Map$Entry;

    .line 749
    .line 750
    invoke-interface {v11}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 751
    .line 752
    .line 753
    move-result-object v13

    .line 754
    check-cast v13, Ljava/util/Locale;

    .line 755
    .line 756
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 757
    .line 758
    .line 759
    move-result-object v11

    .line 760
    check-cast v11, Lkxh;

    .line 761
    .line 762
    invoke-virtual {v8}, Llhc;->h()V

    .line 763
    .line 764
    .line 765
    invoke-virtual {v13}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 766
    .line 767
    .line 768
    move-result-object v13

    .line 769
    move-object/from16 p1, v1

    .line 770
    .line 771
    const-string v1, "toLanguageTag(...)"

    .line 772
    .line 773
    invoke-static {v13, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 774
    .line 775
    .line 776
    invoke-virtual {v8, v13, v11}, Llhc;->g(Ljava/lang/String;Lkxh;)V

    .line 777
    .line 778
    .line 779
    move-object/from16 v1, p1

    .line 780
    .line 781
    goto :goto_c

    .line 782
    :cond_1e
    move-object/from16 p1, v1

    .line 783
    .line 784
    invoke-interface {v14}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 785
    .line 786
    .line 787
    move-result-object v1

    .line 788
    instance-of v10, v1, Ljava/util/Collection;

    .line 789
    .line 790
    if-eqz v10, :cond_1f

    .line 791
    .line 792
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 793
    .line 794
    .line 795
    move-result v11

    .line 796
    if-nez v11, :cond_20

    .line 797
    .line 798
    :cond_1f
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 799
    .line 800
    .line 801
    move-result-object v11

    .line 802
    :goto_d
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 803
    .line 804
    .line 805
    move-result v13

    .line 806
    if-eqz v13, :cond_20

    .line 807
    .line 808
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 809
    .line 810
    .line 811
    move-result-object v13

    .line 812
    check-cast v13, Lkxh;

    .line 813
    .line 814
    move-object/from16 v19, v1

    .line 815
    .line 816
    sget-object v1, Lsyy;->a:Ljava/util/Set;

    .line 817
    .line 818
    invoke-interface {v1, v13}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 819
    .line 820
    .line 821
    move-result v1

    .line 822
    if-nez v1, :cond_23

    .line 823
    .line 824
    move-object/from16 v1, v19

    .line 825
    .line 826
    goto :goto_d

    .line 827
    :cond_20
    move-object/from16 v19, v1

    .line 828
    .line 829
    if-eqz v10, :cond_21

    .line 830
    .line 831
    invoke-interface/range {v19 .. v19}, Ljava/util/Collection;->isEmpty()Z

    .line 832
    .line 833
    .line 834
    move-result v1

    .line 835
    if-nez v1, :cond_23

    .line 836
    .line 837
    :cond_21
    invoke-interface/range {v19 .. v19}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 838
    .line 839
    .line 840
    move-result-object v1

    .line 841
    :goto_e
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 842
    .line 843
    .line 844
    move-result v10

    .line 845
    if-eqz v10, :cond_23

    .line 846
    .line 847
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 848
    .line 849
    .line 850
    move-result-object v10

    .line 851
    check-cast v10, Lkxh;

    .line 852
    .line 853
    sget-object v11, Lsyy;->b:Ljava/util/Set;

    .line 854
    .line 855
    invoke-interface {v11, v10}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 856
    .line 857
    .line 858
    move-result v10

    .line 859
    if-nez v10, :cond_22

    .line 860
    .line 861
    const/4 v1, 0x1

    .line 862
    goto :goto_f

    .line 863
    :cond_22
    goto :goto_e

    .line 864
    :cond_23
    const/4 v1, 0x0

    .line 865
    :goto_f
    invoke-virtual {v7}, Laawz;->O()V

    .line 866
    .line 867
    .line 868
    iget-object v10, v7, Laawz;->b:Laaxe;

    .line 869
    .line 870
    check-cast v10, Lkxj;

    .line 871
    .line 872
    iput-boolean v1, v10, Lkxj;->f:Z

    .line 873
    .line 874
    if-nez p1, :cond_24

    .line 875
    .line 876
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 877
    .line 878
    .line 879
    :cond_24
    if-nez v3, :cond_25

    .line 880
    .line 881
    invoke-static {v15}, Lacyo;->i(Ljava/lang/String;)V

    .line 882
    .line 883
    .line 884
    :cond_25
    if-nez v4, :cond_26

    .line 885
    .line 886
    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    .line 887
    .line 888
    .line 889
    :cond_26
    if-nez p1, :cond_27

    .line 890
    .line 891
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 892
    .line 893
    .line 894
    const/4 v1, 0x0

    .line 895
    goto :goto_10

    .line 896
    :cond_27
    move-object/from16 v1, p1

    .line 897
    .line 898
    :goto_10
    invoke-virtual {v1}, Lkxh;->ordinal()I

    .line 899
    .line 900
    .line 901
    move-result v1

    .line 902
    const/4 v10, 0x1

    .line 903
    if-eq v1, v10, :cond_2c

    .line 904
    .line 905
    const/4 v5, 0x5

    .line 906
    if-eq v1, v5, :cond_2b

    .line 907
    .line 908
    const/16 v5, 0xa

    .line 909
    .line 910
    if-eq v1, v5, :cond_2a

    .line 911
    .line 912
    const/16 v5, 0xd

    .line 913
    .line 914
    if-eq v1, v5, :cond_29

    .line 915
    .line 916
    const/16 v5, 0x12

    .line 917
    .line 918
    if-eq v1, v5, :cond_28

    .line 919
    .line 920
    const/16 v5, 0x2a

    .line 921
    .line 922
    if-eq v1, v5, :cond_29

    .line 923
    .line 924
    packed-switch v1, :pswitch_data_0

    .line 925
    .line 926
    .line 927
    packed-switch v1, :pswitch_data_1

    .line 928
    .line 929
    .line 930
    goto :goto_11

    .line 931
    :pswitch_0
    const v1, 0x7f14011a

    .line 932
    .line 933
    .line 934
    goto :goto_12

    .line 935
    :pswitch_1
    const v1, 0x7f140115

    .line 936
    .line 937
    .line 938
    goto :goto_12

    .line 939
    :pswitch_2
    const v1, 0x7f140114

    .line 940
    .line 941
    .line 942
    goto :goto_12

    .line 943
    :pswitch_3
    const v1, 0x7f140118

    .line 944
    .line 945
    .line 946
    goto :goto_12

    .line 947
    :pswitch_4
    const v1, 0x7f140089

    .line 948
    .line 949
    .line 950
    goto :goto_12

    .line 951
    :pswitch_5
    const v1, 0x7f140119

    .line 952
    .line 953
    .line 954
    goto :goto_12

    .line 955
    :cond_28
    const v1, 0x7f140113

    .line 956
    .line 957
    .line 958
    goto :goto_12

    .line 959
    :cond_29
    :pswitch_6
    const v1, 0x7f140116

    .line 960
    .line 961
    .line 962
    goto :goto_12

    .line 963
    :cond_2a
    const v1, 0x7f14011b

    .line 964
    .line 965
    .line 966
    goto :goto_12

    .line 967
    :cond_2b
    const v1, 0x7f140117

    .line 968
    .line 969
    .line 970
    goto :goto_12

    .line 971
    :cond_2c
    :goto_11
    const/4 v1, 0x0

    .line 972
    :goto_12
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 973
    .line 974
    .line 975
    move-result-object v1

    .line 976
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 977
    .line 978
    .line 979
    move-result v5

    .line 980
    if-nez v5, :cond_2d

    .line 981
    .line 982
    const/4 v1, 0x0

    .line 983
    :cond_2d
    if-eqz v1, :cond_2e

    .line 984
    .line 985
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 986
    .line 987
    .line 988
    move-result v1

    .line 989
    invoke-static {v3, v1, v6}, Lsyy;->a(Ljava/util/Locale;ILuci;)Ljava/lang/String;

    .line 990
    .line 991
    .line 992
    move-result-object v1

    .line 993
    goto :goto_13

    .line 994
    :cond_2e
    const/4 v1, 0x0

    .line 995
    :goto_13
    if-eqz v1, :cond_2f

    .line 996
    .line 997
    move-object v9, v1

    .line 998
    :cond_2f
    invoke-virtual {v7}, Laawz;->O()V

    .line 999
    .line 1000
    .line 1001
    iget-object v1, v7, Laawz;->b:Laaxe;

    .line 1002
    .line 1003
    check-cast v1, Lkxj;

    .line 1004
    .line 1005
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1006
    .line 1007
    .line 1008
    iput-object v9, v1, Lkxj;->g:Ljava/lang/String;

    .line 1009
    .line 1010
    sget-object v1, Lkxf;->a:Lkxf;

    .line 1011
    .line 1012
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1013
    .line 1014
    .line 1015
    move-result-object v3

    .line 1016
    if-nez v3, :cond_30

    .line 1017
    .line 1018
    const-string v5, "builder"

    .line 1019
    .line 1020
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 1021
    .line 1022
    .line 1023
    :cond_30
    new-instance v5, Laazx;

    .line 1024
    .line 1025
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 1026
    .line 1027
    check-cast v6, Lkxf;

    .line 1028
    .line 1029
    iget-object v6, v6, Lkxf;->b:Laaxu;

    .line 1030
    .line 1031
    invoke-static {v6}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 1032
    .line 1033
    .line 1034
    move-result-object v6

    .line 1035
    const-string v9, "getLocalesEligibleForDownloadDialogList(...)"

    .line 1036
    .line 1037
    invoke-static {v6, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1038
    .line 1039
    .line 1040
    invoke-direct {v5, v6}, Laazx;-><init>(Ljava/util/List;)V

    .line 1041
    .line 1042
    .line 1043
    new-instance v5, Ljava/util/LinkedHashMap;

    .line 1044
    .line 1045
    invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

    .line 1046
    .line 1047
    .line 1048
    invoke-interface {v14}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v6

    .line 1052
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1053
    .line 1054
    .line 1055
    move-result-object v6

    .line 1056
    :goto_14
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 1057
    .line 1058
    .line 1059
    move-result v9

    .line 1060
    if-eqz v9, :cond_32

    .line 1061
    .line 1062
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1063
    .line 1064
    .line 1065
    move-result-object v9

    .line 1066
    check-cast v9, Ljava/util/Map$Entry;

    .line 1067
    .line 1068
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1069
    .line 1070
    .line 1071
    move-result-object v10

    .line 1072
    check-cast v10, Lkxh;

    .line 1073
    .line 1074
    sget-object v11, Lkxh;->D:Lkxh;

    .line 1075
    .line 1076
    if-ne v10, v11, :cond_31

    .line 1077
    .line 1078
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1079
    .line 1080
    .line 1081
    move-result-object v10

    .line 1082
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1083
    .line 1084
    .line 1085
    move-result-object v9

    .line 1086
    invoke-virtual {v5, v10, v9}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1087
    .line 1088
    .line 1089
    :cond_31
    goto :goto_14

    .line 1090
    :cond_32
    new-instance v6, Ljava/util/ArrayList;

    .line 1091
    .line 1092
    invoke-interface {v5}, Ljava/util/Map;->size()I

    .line 1093
    .line 1094
    .line 1095
    move-result v9

    .line 1096
    invoke-direct {v6, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 1097
    .line 1098
    .line 1099
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 1100
    .line 1101
    .line 1102
    move-result-object v5

    .line 1103
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1104
    .line 1105
    .line 1106
    move-result-object v5

    .line 1107
    :goto_15
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 1108
    .line 1109
    .line 1110
    move-result v9

    .line 1111
    if-eqz v9, :cond_33

    .line 1112
    .line 1113
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1114
    .line 1115
    .line 1116
    move-result-object v9

    .line 1117
    check-cast v9, Ljava/util/Map$Entry;

    .line 1118
    .line 1119
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1120
    .line 1121
    .line 1122
    move-result-object v9

    .line 1123
    check-cast v9, Ljava/util/Locale;

    .line 1124
    .line 1125
    invoke-virtual {v9}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 1126
    .line 1127
    .line 1128
    move-result-object v9

    .line 1129
    invoke-interface {v6, v9}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 1130
    .line 1131
    .line 1132
    goto :goto_15

    .line 1133
    :cond_33
    invoke-virtual {v3}, Laawz;->O()V

    .line 1134
    .line 1135
    .line 1136
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 1137
    .line 1138
    check-cast v5, Lkxf;

    .line 1139
    .line 1140
    iget-object v9, v5, Lkxf;->b:Laaxu;

    .line 1141
    .line 1142
    invoke-interface {v9}, Laaxu;->c()Z

    .line 1143
    .line 1144
    .line 1145
    move-result v10

    .line 1146
    if-nez v10, :cond_34

    .line 1147
    .line 1148
    invoke-interface {v9}, Laaxu;->size()I

    .line 1149
    .line 1150
    .line 1151
    move-result v10

    .line 1152
    const/4 v11, 0x1

    .line 1153
    shl-int/2addr v10, v11

    .line 1154
    invoke-interface {v9, v10}, Laaxu;->e(I)Laaxu;

    .line 1155
    .line 1156
    .line 1157
    move-result-object v9

    .line 1158
    iput-object v9, v5, Lkxf;->b:Laaxu;

    .line 1159
    .line 1160
    goto :goto_16

    .line 1161
    :cond_34
    const/4 v11, 0x1

    .line 1162
    :goto_16
    iget-object v5, v5, Lkxf;->b:Laaxu;

    .line 1163
    .line 1164
    invoke-static {v6, v5}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1165
    .line 1166
    .line 1167
    invoke-virtual {v3}, Laawz;->O()V

    .line 1168
    .line 1169
    .line 1170
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 1171
    .line 1172
    check-cast v5, Lkxf;

    .line 1173
    .line 1174
    iput v11, v5, Lkxf;->c:I

    .line 1175
    .line 1176
    invoke-virtual {v3}, Laawz;->O()V

    .line 1177
    .line 1178
    .line 1179
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 1180
    .line 1181
    check-cast v5, Lkxf;

    .line 1182
    .line 1183
    iput v11, v5, Lkxf;->d:I

    .line 1184
    .line 1185
    iget v5, v2, Lsyx;->b:I

    .line 1186
    .line 1187
    invoke-virtual {v3}, Laawz;->O()V

    .line 1188
    .line 1189
    .line 1190
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 1191
    .line 1192
    check-cast v6, Lkxf;

    .line 1193
    .line 1194
    add-int/lit8 v5, v5, -0x2

    .line 1195
    .line 1196
    iput v5, v6, Lkxf;->e:I

    .line 1197
    .line 1198
    iget-object v2, v2, Lsyx;->a:Ljava/lang/String;

    .line 1199
    .line 1200
    const-string v5, "value"

    .line 1201
    .line 1202
    if-nez v2, :cond_35

    .line 1203
    .line 1204
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 1205
    .line 1206
    .line 1207
    :cond_35
    invoke-virtual {v3}, Laawz;->O()V

    .line 1208
    .line 1209
    .line 1210
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 1211
    .line 1212
    check-cast v6, Lkxf;

    .line 1213
    .line 1214
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1215
    .line 1216
    .line 1217
    iput-object v2, v6, Lkxf;->f:Ljava/lang/String;

    .line 1218
    .line 1219
    invoke-virtual {v3}, Laawz;->O()V

    .line 1220
    .line 1221
    .line 1222
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 1223
    .line 1224
    check-cast v2, Lkxf;

    .line 1225
    .line 1226
    const/4 v10, 0x1

    .line 1227
    iput-boolean v10, v2, Lkxf;->g:Z

    .line 1228
    .line 1229
    invoke-virtual {v3}, Laawz;->O()V

    .line 1230
    .line 1231
    .line 1232
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 1233
    .line 1234
    check-cast v2, Lkxf;

    .line 1235
    .line 1236
    iput-boolean v10, v2, Lkxf;->h:Z

    .line 1237
    .line 1238
    invoke-virtual {v3}, Laawz;->O()V

    .line 1239
    .line 1240
    .line 1241
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 1242
    .line 1243
    check-cast v2, Lkxf;

    .line 1244
    .line 1245
    iput-boolean v10, v2, Lkxf;->i:Z

    .line 1246
    .line 1247
    if-nez v4, :cond_36

    .line 1248
    .line 1249
    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    .line 1250
    .line 1251
    .line 1252
    :cond_36
    iget-object v2, v4, Lesx;->e:Ljava/lang/String;

    .line 1253
    .line 1254
    const-string v6, "getPrimaryLocaleLanguageTag(...)"

    .line 1255
    .line 1256
    invoke-static {v2, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1257
    .line 1258
    .line 1259
    invoke-static {v2}, Lvki;->aR(Ljava/lang/String;)Ljava/lang/String;

    .line 1260
    .line 1261
    .line 1262
    move-result-object v2

    .line 1263
    invoke-static {v2}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 1264
    .line 1265
    .line 1266
    move-result-object v2

    .line 1267
    const-string v9, "forLanguageTag(...)"

    .line 1268
    .line 1269
    invoke-static {v2, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1270
    .line 1271
    .line 1272
    invoke-virtual {v12, v2, v4}, Ltfc;->d(Ljava/util/Locale;Lesx;)Z

    .line 1273
    .line 1274
    .line 1275
    move-result v2

    .line 1276
    invoke-virtual {v3}, Laawz;->O()V

    .line 1277
    .line 1278
    .line 1279
    iget-object v10, v3, Laawz;->b:Laaxe;

    .line 1280
    .line 1281
    check-cast v10, Lkxf;

    .line 1282
    .line 1283
    iput-boolean v2, v10, Lkxf;->j:Z

    .line 1284
    .line 1285
    new-instance v2, Laazx;

    .line 1286
    .line 1287
    iget-object v10, v10, Lkxf;->k:Laaxu;

    .line 1288
    .line 1289
    invoke-static {v10}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 1290
    .line 1291
    .line 1292
    move-result-object v10

    .line 1293
    const-string v11, "getMultiLangLocalesList(...)"

    .line 1294
    .line 1295
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1296
    .line 1297
    .line 1298
    invoke-direct {v2, v10}, Laazx;-><init>(Ljava/util/List;)V

    .line 1299
    .line 1300
    .line 1301
    if-nez v4, :cond_37

    .line 1302
    .line 1303
    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    .line 1304
    .line 1305
    .line 1306
    :cond_37
    iget-object v2, v4, Lesx;->e:Ljava/lang/String;

    .line 1307
    .line 1308
    invoke-static {v2, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1309
    .line 1310
    .line 1311
    invoke-static {v2}, Lvki;->aR(Ljava/lang/String;)Ljava/lang/String;

    .line 1312
    .line 1313
    .line 1314
    move-result-object v2

    .line 1315
    invoke-static {v2}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 1316
    .line 1317
    .line 1318
    move-result-object v2

    .line 1319
    invoke-static {v2, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1320
    .line 1321
    .line 1322
    invoke-virtual {v12, v2, v4}, Ltfc;->b(Ljava/util/Locale;Lesx;)Ljava/util/List;

    .line 1323
    .line 1324
    .line 1325
    move-result-object v2

    .line 1326
    new-instance v4, Ljava/util/ArrayList;

    .line 1327
    .line 1328
    const/16 v6, 0xa

    .line 1329
    .line 1330
    invoke-static {v2, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 1331
    .line 1332
    .line 1333
    move-result v6

    .line 1334
    invoke-direct {v4, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 1335
    .line 1336
    .line 1337
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 1338
    .line 1339
    .line 1340
    move-result-object v2

    .line 1341
    :goto_17
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1342
    .line 1343
    .line 1344
    move-result v6

    .line 1345
    if-eqz v6, :cond_38

    .line 1346
    .line 1347
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1348
    .line 1349
    .line 1350
    move-result-object v6

    .line 1351
    check-cast v6, Ljava/util/Locale;

    .line 1352
    .line 1353
    invoke-static {v6}, Lvki;->aS(Ljava/util/Locale;)Ljava/lang/String;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v6

    .line 1357
    invoke-interface {v4, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 1358
    .line 1359
    .line 1360
    goto :goto_17

    .line 1361
    :cond_38
    invoke-virtual {v3}, Laawz;->O()V

    .line 1362
    .line 1363
    .line 1364
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 1365
    .line 1366
    check-cast v2, Lkxf;

    .line 1367
    .line 1368
    iget-object v6, v2, Lkxf;->k:Laaxu;

    .line 1369
    .line 1370
    invoke-interface {v6}, Laaxu;->c()Z

    .line 1371
    .line 1372
    .line 1373
    move-result v9

    .line 1374
    if-nez v9, :cond_39

    .line 1375
    .line 1376
    invoke-interface {v6}, Laaxu;->size()I

    .line 1377
    .line 1378
    .line 1379
    move-result v9

    .line 1380
    const/4 v10, 0x1

    .line 1381
    shl-int/2addr v9, v10

    .line 1382
    invoke-interface {v6, v9}, Laaxu;->e(I)Laaxu;

    .line 1383
    .line 1384
    .line 1385
    move-result-object v6

    .line 1386
    iput-object v6, v2, Lkxf;->k:Laaxu;

    .line 1387
    .line 1388
    goto :goto_18

    .line 1389
    :cond_39
    const/4 v10, 0x1

    .line 1390
    :goto_18
    iget-object v2, v2, Lkxf;->k:Laaxu;

    .line 1391
    .line 1392
    invoke-static {v4, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1393
    .line 1394
    .line 1395
    invoke-virtual {v3}, Laawz;->O()V

    .line 1396
    .line 1397
    .line 1398
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 1399
    .line 1400
    check-cast v2, Lkxf;

    .line 1401
    .line 1402
    iput-boolean v10, v2, Lkxf;->l:Z

    .line 1403
    .line 1404
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1405
    .line 1406
    .line 1407
    move-result-object v2

    .line 1408
    const-string v3, "build(...)"

    .line 1409
    .line 1410
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1411
    .line 1412
    .line 1413
    check-cast v2, Lkxf;

    .line 1414
    .line 1415
    if-nez v2, :cond_3a

    .line 1416
    .line 1417
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 1418
    .line 1419
    .line 1420
    :cond_3a
    invoke-virtual {v7}, Laawz;->O()V

    .line 1421
    .line 1422
    .line 1423
    iget-object v3, v7, Laawz;->b:Laaxe;

    .line 1424
    .line 1425
    check-cast v3, Lkxj;

    .line 1426
    .line 1427
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1428
    .line 1429
    .line 1430
    iput-object v2, v3, Lkxj;->h:Lkxf;

    .line 1431
    .line 1432
    iget v2, v3, Lkxj;->b:I

    .line 1433
    .line 1434
    const/16 v18, 0x1

    .line 1435
    .line 1436
    or-int/lit8 v2, v2, 0x1

    .line 1437
    .line 1438
    iput v2, v3, Lkxj;->b:I

    .line 1439
    .line 1440
    invoke-virtual {v8}, Llhc;->e()Lkxj;

    .line 1441
    .line 1442
    .line 1443
    move-result-object v3

    .line 1444
    iget-object v2, v3, Lkxj;->h:Lkxf;

    .line 1445
    .line 1446
    if-eqz v2, :cond_3b

    .line 1447
    .line 1448
    move-object v1, v2

    .line 1449
    :cond_3b
    iget v1, v1, Lkxf;->e:I

    .line 1450
    .line 1451
    invoke-static {v1}, Lktq;->g(I)I

    .line 1452
    .line 1453
    .line 1454
    move-result v10

    .line 1455
    if-nez v10, :cond_3c

    .line 1456
    .line 1457
    const/4 v10, 0x1

    .line 1458
    :cond_3c
    add-int/lit8 v10, v10, -0x2

    .line 1459
    .line 1460
    const/4 v1, 0x2

    .line 1461
    if-eq v10, v1, :cond_3d

    .line 1462
    .line 1463
    const/4 v7, 0x3

    .line 1464
    if-eq v10, v7, :cond_3d

    .line 1465
    .line 1466
    iget-object v0, v0, Lsyv;->r:Ltfc;

    .line 1467
    .line 1468
    iget-object v0, v0, Ltfc;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1469
    .line 1470
    const/4 v10, 0x1

    .line 1471
    invoke-virtual {v0, v10}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 1472
    .line 1473
    .line 1474
    goto :goto_19

    .line 1475
    :cond_3d
    iget-object v0, v0, Lsyv;->r:Ltfc;

    .line 1476
    .line 1477
    iget-object v0, v0, Ltfc;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1478
    .line 1479
    const/4 v1, 0x0

    .line 1480
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 1481
    .line 1482
    .line 1483
    :cond_3e
    :goto_19
    return-object v3

    .line 1484
    nop

    .line 1485
    :pswitch_data_0
    .packed-switch 0x15
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_6
        :pswitch_2
        :pswitch_1
    .end packed-switch

    .line 1486
    .line 1487
    .line 1488
    .line 1489
    .line 1490
    .line 1491
    .line 1492
    .line 1493
    .line 1494
    .line 1495
    .line 1496
    .line 1497
    .line 1498
    .line 1499
    .line 1500
    .line 1501
    .line 1502
    .line 1503
    :pswitch_data_1
    .packed-switch 0x1d
        :pswitch_6
        :pswitch_6
        :pswitch_0
    .end packed-switch
.end method

.method public final k(Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p1, Lsyt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lsyt;

    .line 7
    .line 8
    iget v1, v0, Lsyt;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsyt;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsyt;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lsyt;-><init>(Lsyv;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lsyt;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsyt;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lsyv;->s:Lvet;

    .line 52
    .line 53
    iput v3, v0, Lsyt;->c:I

    .line 54
    .line 55
    invoke-virtual {p0, v0}, Lvet;->e(Lacvx;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    if-eq p1, v1, :cond_3

    .line 60
    .line 61
    :goto_1
    check-cast p1, Ljava/lang/Boolean;

    .line 62
    .line 63
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    new-instance v1, Luuh;

    .line 68
    .line 69
    invoke-direct {v1, p0}, Luuh;-><init>(Z)V

    .line 70
    .line 71
    .line 72
    :cond_3
    return-object v1
.end method

.method public final l(Ljava/util/Locale;Lacvx;)Ljava/lang/Object;
    .locals 12

    .line 1
    instance-of v0, p2, Lsyu;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lsyu;

    .line 7
    .line 8
    iget v1, v0, Lsyu;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsyu;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsyu;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lsyu;-><init>(Lsyv;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lsyu;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsyu;->c:I

    .line 30
    .line 31
    const-string v3, "triggerProactiveLanguagePackUpdate"

    .line 32
    .line 33
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 34
    .line 35
    const/4 v5, 0x2

    .line 36
    const/4 v6, 0x1

    .line 37
    const/4 v7, 0x0

    .line 38
    const-string v8, "get(...)"

    .line 39
    .line 40
    const-string v9, "toLanguageTag(...)"

    .line 41
    .line 42
    const-string v10, "EligibilityChecker.kt"

    .line 43
    .line 44
    if-eqz v2, :cond_3

    .line 45
    .line 46
    if-eq v2, v6, :cond_2

    .line 47
    .line 48
    if-ne v2, v5, :cond_1

    .line 49
    .line 50
    iget-object p1, v0, Lsyu;->d:Ljava/util/Locale;

    .line 51
    .line 52
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    goto/16 :goto_2

    .line 56
    .line 57
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 58
    .line 59
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 60
    .line 61
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0

    .line 65
    :cond_2
    iget-object p1, v0, Lsyu;->e:Ltds;

    .line 66
    .line 67
    iget-object v2, v0, Lsyu;->d:Ljava/util/Locale;

    .line 68
    .line 69
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    iget-object p2, p0, Lsyv;->i:Labso;

    .line 77
    .line 78
    invoke-interface {p2}, Labso;->get()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p2

    .line 82
    invoke-static {p2, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    check-cast p2, Ltds;

    .line 86
    .line 87
    invoke-virtual {p1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    invoke-static {v2, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    iput-object p1, v0, Lsyu;->d:Ljava/util/Locale;

    .line 95
    .line 96
    iput-object p2, v0, Lsyu;->e:Ltds;

    .line 97
    .line 98
    iput v6, v0, Lsyu;->c:I

    .line 99
    .line 100
    invoke-virtual {p2, v2, v0}, Ltds;->a(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    if-eq v2, v1, :cond_6

    .line 105
    .line 106
    move-object v11, v2

    .line 107
    move-object v2, p1

    .line 108
    move-object p1, p2

    .line 109
    move-object p2, v11

    .line 110
    :goto_1
    check-cast p2, Ljava/lang/Boolean;

    .line 111
    .line 112
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 113
    .line 114
    .line 115
    move-result p2

    .line 116
    if-nez p2, :cond_4

    .line 117
    .line 118
    sget-object p1, Lsyv;->a:Lxhg;

    .line 119
    .line 120
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    const/16 p2, 0x21a

    .line 125
    .line 126
    invoke-interface {p1, v4, v3, p2, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p1, Lxhd;

    .line 131
    .line 132
    const-string p2, "Never attempted LP download before, triggering download for potential updates [SD]"

    .line 133
    .line 134
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    iget-object p0, p0, Lsyv;->h:Labso;

    .line 138
    .line 139
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    invoke-static {p0, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    check-cast p0, Ltdk;

    .line 147
    .line 148
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    invoke-static {p1, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    sget-object p2, Ltee;->c:Ltee;

    .line 156
    .line 157
    invoke-virtual {p0, p1, p2, v7}, Ltdk;->c(Ljava/lang/String;Ltee;Ljava/util/function/Consumer;)V

    .line 158
    .line 159
    .line 160
    goto :goto_3

    .line 161
    :cond_4
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object p2

    .line 165
    invoke-static {p2, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    iput-object v2, v0, Lsyu;->d:Ljava/util/Locale;

    .line 169
    .line 170
    iput-object v7, v0, Lsyu;->e:Ltds;

    .line 171
    .line 172
    iput v5, v0, Lsyu;->c:I

    .line 173
    .line 174
    invoke-virtual {p1, p2, v0}, Ltds;->c(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object p2

    .line 178
    if-eq p2, v1, :cond_6

    .line 179
    .line 180
    move-object p1, v2

    .line 181
    :goto_2
    check-cast p2, Ljava/lang/Boolean;

    .line 182
    .line 183
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 184
    .line 185
    .line 186
    move-result p2

    .line 187
    if-nez p2, :cond_5

    .line 188
    .line 189
    sget-object p2, Lsyv;->a:Lxhg;

    .line 190
    .line 191
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 192
    .line 193
    .line 194
    move-result-object p2

    .line 195
    const/16 v0, 0x222

    .line 196
    .line 197
    invoke-interface {p2, v4, v3, v0, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p2

    .line 201
    check-cast p2, Lxhd;

    .line 202
    .line 203
    const-string v0, "Haven\'t attempted update in a while, triggering update [SD]"

    .line 204
    .line 205
    invoke-interface {p2, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    iget-object p0, p0, Lsyv;->h:Labso;

    .line 209
    .line 210
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    invoke-static {p0, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    check-cast p0, Ltdk;

    .line 218
    .line 219
    invoke-virtual {p1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    invoke-static {p1, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    sget-object p2, Ltee;->c:Ltee;

    .line 227
    .line 228
    invoke-virtual {p0, p1, p2, v7}, Ltdk;->c(Ljava/lang/String;Ltee;Ljava/util/function/Consumer;)V

    .line 229
    .line 230
    .line 231
    :cond_5
    :goto_3
    sget-object v1, Lactx;->a:Lactx;

    .line 232
    .line 233
    :cond_6
    return-object v1
.end method
