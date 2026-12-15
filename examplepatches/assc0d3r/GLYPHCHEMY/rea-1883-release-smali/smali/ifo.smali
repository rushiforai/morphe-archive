.class public final Lifo;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lphq;

.field public final c:Lqzm;

.field public d:Lpgl;

.field public e:Lwyx;

.field public f:I

.field public g:J

.field public h:Z

.field private final i:Lqhw;

.field private j:Landroid/widget/FrameLayout;

.field private k:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/languagepromo/LanguagePromoExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lifo;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lphq;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lifo;->b:Lphq;

    .line 5
    .line 6
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lifo;->c:Lqzm;

    .line 11
    .line 12
    iput-object p3, p0, Lifo;->i:Lqhw;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final e(Ljava/util/List;)Lycb;
    .locals 4

    .line 1
    invoke-static {p1}, Lxku;->aJ(Ljava/lang/Iterable;)Laccp;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lffi;

    .line 6
    .line 7
    const/16 v2, 0xd

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    invoke-direct {v1, p0, p1, v2, v3}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 11
    .line 12
    .line 13
    sget-object p0, Lnqi;->b:Lnqi;

    .line 14
    .line 15
    invoke-virtual {v0, v1, p0}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 22

    move-object/from16 v1, p0

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    const/4 v6, 0x0

    iput-boolean v6, v1, Lifo;->k:Z

    const-wide/16 v2, 0x0

    iput-wide v2, v1, Lifo;->g:J

    iput-boolean v6, v1, Lifo;->h:Z

    .line 2
    sget-object v0, Lifp;->a:Lona;

    .line 3
    invoke-virtual {v0}, Lona;->l()Laayi;

    move-result-object v0

    check-cast v0, Lifw;

    iget-object v0, v0, Lifw;->b:Laaxu;

    .line 4
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    move-result v4

    const/4 v5, 0x4

    const-string v7, "getSuggestedLanguages"

    const-string v8, "com/google/android/apps/inputmethod/libs/languagepromo/LanguagePromoExtension"

    const-string v15, "LanguagePromoExtension.java"

    if-eqz v4, :cond_0

    sget-object v0, Lifo;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 5
    check-cast v0, Lxhd;

    const/16 v4, 0xc5

    invoke-interface {v0, v8, v7, v4, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v4, "Not show language promo: empty suggested languages."

    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 6
    sget-object v0, Lxed;->a:Lwyx;

    goto/16 :goto_3

    .line 7
    :cond_0
    invoke-static {}, Lphn;->a()Lwyx;

    move-result-object v4

    new-instance v9, Lwys;

    .line 8
    invoke-direct {v9, v5}, Lwym;-><init>(I)V

    sget-object v10, Lifp;->e:Lomh;

    .line 9
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/lang/Long;

    invoke-virtual {v10}, Ljava/lang/Long;->longValue()J

    move-result-wide v17

    .line 10
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v19

    move/from16 v20, v6

    :goto_0
    invoke-interface/range {v19 .. v19}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_3

    invoke-interface/range {v19 .. v19}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lifv;

    iget-object v11, v0, Lifv;->b:Ljava/lang/String;

    .line 11
    :try_start_0
    invoke-static {v11}, Lskw;->g(Ljava/lang/String;)Lskw;

    move-result-object v10

    iget-object v12, v1, Lifo;->b:Lphq;

    .line 12
    invoke-interface {v12}, Lphq;->c()Lxaf;

    move-result-object v12

    invoke-virtual {v12, v10}, Lxaf;->contains(Ljava/lang/Object;)Z

    move-result v12

    if-nez v12, :cond_1

    sget-object v0, Lifo;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    const/16 v10, 0xd4

    invoke-interface {v0, v8, v7, v10, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v10, "No entries match the suggested language tag \"%s\""

    invoke-interface {v0, v10, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    goto :goto_1

    .line 14
    :cond_1
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v12

    new-instance v13, Lfum;

    const/16 v14, 0x14

    invoke-direct {v13, v10, v14}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 15
    invoke-interface {v12, v13}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    move-result v10
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    if-nez v10, :cond_2

    .line 16
    invoke-virtual {v9, v0}, Lwys;->h(Ljava/lang/Object;)V

    add-int/lit8 v0, v20, 0x1

    int-to-long v10, v0

    cmp-long v10, v10, v17

    if-eqz v10, :cond_3

    move/from16 v20, v0

    :cond_2
    :goto_1
    move-object/from16 v21, v9

    goto :goto_2

    :catch_0
    move-exception v0

    move-object/from16 v16, v0

    .line 17
    sget-object v0, Lifo;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    const-string v10, "Failed to create language tag from \"%s\""

    const/16 v14, 0xde

    .line 18
    const-string v12, "com/google/android/apps/inputmethod/libs/languagepromo/LanguagePromoExtension"

    const-string v13, "getSuggestedLanguages"

    move-object/from16 v21, v9

    move-object v9, v0

    invoke-static/range {v9 .. v16}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    :goto_2
    move-object/from16 v9, v21

    goto :goto_0

    :cond_3
    move-object/from16 v21, v9

    .line 19
    invoke-virtual/range {v21 .. v21}, Lwys;->g()Lwyx;

    move-result-object v0

    .line 20
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_4

    sget-object v4, Lifo;->a:Lxhg;

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v4

    .line 21
    check-cast v4, Lxhd;

    const/16 v9, 0xea

    invoke-interface {v4, v8, v7, v9, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v4

    check-cast v4, Lxhd;

    const-string v7, "Not show language promo: suggested languages are invalid or have already been installed by the user."

    invoke-interface {v4, v7}, Lxhd;->t(Ljava/lang/String;)V

    :cond_4
    :goto_3
    move-object v7, v0

    .line 22
    invoke-virtual {v7}, Lwyx;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_b

    iget-object v0, v1, Lifo;->c:Lqzm;

    const-string v4, "pref_key_language_promo_selected"

    .line 23
    invoke-virtual {v0, v4, v6, v6}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    move-result v4

    if-nez v4, :cond_b

    const-string v4, "pref_key_language_promo_shown_count"

    .line 24
    invoke-virtual {v0, v4, v2, v3}, Lcgm;->c(Ljava/lang/String;J)J

    move-result-wide v9

    sget-object v4, Lifp;->b:Lomh;

    .line 25
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Long;

    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    move-result-wide v11

    cmp-long v4, v9, v11

    const-string v9, "LanguagePromoExtension.java"

    const-string v10, "checkDisplayPreconditions"

    if-ltz v4, :cond_5

    sget-object v0, Lifo;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    const/16 v1, 0xab

    invoke-interface {v0, v8, v10, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Not show language promo: exceeds the max display times."

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    return v6

    :cond_5
    const-string v4, "pref_key_language_promo_last_shown_seconds"

    .line 27
    invoke-virtual {v0, v4, v2, v3}, Lcgm;->c(Ljava/lang/String;J)J

    move-result-wide v2

    sget-object v0, Lifp;->c:Lomh;

    .line 28
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Long;

    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    move-result-wide v11

    add-long/2addr v2, v11

    .line 29
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    move-result-object v0

    .line 30
    invoke-virtual {v0}, Lj$/time/Instant;->getEpochSecond()J

    move-result-wide v11

    cmp-long v0, v2, v11

    if-lez v0, :cond_6

    sget-object v0, Lifo;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    const/16 v1, 0xb1

    invoke-interface {v0, v8, v10, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Not show language promo: last show time within the min time interval."

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    return v6

    .line 32
    :cond_6
    invoke-static/range {p2 .. p2}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    move-result v0

    if-nez v0, :cond_7

    sget-object v0, Lifo;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 33
    check-cast v0, Lxhd;

    const/16 v1, 0xb5

    invoke-interface {v0, v8, v10, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Not show language promo: not a normal text input box."

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    return v6

    .line 34
    :cond_7
    invoke-static {}, Laakf;->l()Lpho;

    move-result-object v0

    if-nez v0, :cond_8

    sget-object v0, Lifo;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    const-string v1, "onActivate"

    const/16 v2, 0x8a

    invoke-interface {v0, v8, v1, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Current input method entry is null."

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    return v6

    :cond_8
    new-instance v2, Landroid/widget/FrameLayout;

    .line 36
    invoke-interface/range {p1 .. p1}, Lpho;->a()Landroid/content/Context;

    move-result-object v3

    invoke-direct {v2, v3}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    iput-object v2, v1, Lifo;->j:Landroid/widget/FrameLayout;

    const/4 v2, 0x0

    iput-object v2, v1, Lifo;->e:Lwyx;

    const/4 v2, -0x1

    iput v2, v1, Lifo;->f:I

    .line 37
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    move-result-object v8

    .line 38
    sget-object v0, Lrbk;->a:Ljava/util/Set;

    new-instance v9, Lrbj;

    invoke-direct {v9}, Lrbj;-><init>()V

    sget-object v0, Lrbl;->p:Lrbl;

    .line 39
    invoke-virtual {v9, v0}, Lrbj;->b(Lrbl;)V

    const-string v0, "LANGUAGE_PROMO"

    .line 40
    invoke-virtual {v9, v0}, Lrbj;->d(Ljava/lang/String;)V

    .line 41
    invoke-virtual {v9}, Lrbj;->c()V

    new-instance v10, Lwys;

    .line 42
    invoke-direct {v10, v5}, Lwym;-><init>(I)V

    .line 43
    invoke-static {v8}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    move-result-object v0

    const v2, 0x7f0e0577

    iget-object v3, v1, Lifo;->j:Landroid/widget/FrameLayout;

    .line 44
    invoke-virtual {v0, v2, v3, v6}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    move-result-object v0

    .line 45
    invoke-virtual {v10, v0}, Lwys;->h(Ljava/lang/Object;)V

    move v0, v6

    :goto_4
    move-object v2, v7

    check-cast v2, Lxed;

    iget v2, v2, Lxed;->d:I

    if-ge v0, v2, :cond_a

    .line 46
    invoke-virtual {v7, v0}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v2

    move-object v4, v2

    check-cast v4, Lifv;

    iget-object v2, v4, Lifv;->b:Ljava/lang/String;

    .line 47
    invoke-static {v2}, Lskw;->g(Ljava/lang/String;)Lskw;

    move-result-object v2

    .line 48
    invoke-static {v8}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    move-result-object v3

    const v5, 0x7f0e0578

    iget-object v11, v1, Lifo;->j:Landroid/widget/FrameLayout;

    .line 49
    invoke-virtual {v3, v5, v11, v6}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    move-result-object v11

    const v3, 0x7f0b0605

    .line 50
    invoke-virtual {v11, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/TextView;

    .line 51
    invoke-virtual {v2}, Lskw;->t()Ljava/util/Locale;

    move-result-object v5

    sget-object v12, Lifp;->d:Lomh;

    .line 52
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Ljava/lang/Boolean;

    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v12

    if-eqz v12, :cond_9

    .line 53
    invoke-virtual {v1}, Lojv;->af()Landroid/content/Context;

    move-result-object v12

    invoke-virtual {v2, v12, v5}, Lskw;->o(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/CharSequence;

    move-result-object v5

    goto :goto_5

    .line 54
    :cond_9
    iget-object v12, v2, Lskw;->g:Ljava/lang/String;

    invoke-static {v12}, Lskw;->g(Ljava/lang/String;)Lskw;

    move-result-object v12

    .line 55
    invoke-virtual {v1}, Lojv;->af()Landroid/content/Context;

    move-result-object v13

    invoke-virtual {v12, v13, v5}, Lskw;->o(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/CharSequence;

    move-result-object v5

    .line 56
    :goto_5
    invoke-virtual {v3, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    add-int/lit8 v3, v0, 0x1

    new-instance v0, Lvsw;

    const/4 v5, 0x1

    invoke-direct/range {v0 .. v5}, Lvsw;-><init>(Lifo;Lskw;ILifv;I)V

    .line 57
    invoke-virtual {v11, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 58
    invoke-virtual {v10, v11}, Lwys;->h(Ljava/lang/Object;)V

    move v0, v3

    goto :goto_4

    .line 59
    :cond_a
    invoke-static {v8}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    move-result-object v0

    const v2, 0x7f0e0579

    iget-object v3, v1, Lifo;->j:Landroid/widget/FrameLayout;

    .line 60
    invoke-virtual {v0, v2, v3, v6}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    move-result-object v0

    new-instance v2, Lhrb;

    const/16 v3, 0xd

    invoke-direct {v2, v1, v8, v3}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 61
    invoke-virtual {v0, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 62
    invoke-virtual {v10, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 63
    invoke-virtual {v10}, Lwys;->g()Lwyx;

    move-result-object v0

    .line 64
    invoke-virtual {v9, v0}, Lrbj;->e(Ljava/util/List;)V

    new-instance v0, Lqm;

    const/16 v2, 0xe

    invoke-direct {v0, v1, v7, v2}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    iput-object v0, v9, Lrbj;->b:Lacxh;

    new-instance v0, Ldlu;

    const/16 v2, 0x11

    invoke-direct {v0, v1, v2}, Ldlu;-><init>(Ljava/lang/Object;I)V

    iput-object v0, v9, Lrbj;->d:Lacxh;

    new-instance v0, Lcti;

    const/16 v2, 0xc

    invoke-direct {v0, v2}, Lcti;-><init>(I)V

    iput-object v0, v9, Lrbj;->f:Lacxh;

    new-instance v0, Lcti;

    invoke-direct {v0, v3}, Lcti;-><init>(I)V

    iput-object v0, v9, Lrbj;->e:Lacxh;

    .line 65
    invoke-virtual {v9}, Lrbj;->a()Lrbk;

    move-result-object v0

    sget-object v2, Lpvy;->a:Lpvy;

    .line 66
    invoke-static {v0, v2}, Lrbg;->a(Lrbk;Lpvy;)V

    const/4 v6, 0x1

    iput-boolean v6, v1, Lifo;->k:Z

    :cond_b
    return v6
.end method

.method public final hp()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lifo;->j:Landroid/widget/FrameLayout;

    .line 3
    .line 4
    iget-boolean v0, p0, Lifo;->k:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lifo;->t()V

    .line 9
    .line 10
    .line 11
    :cond_0
    invoke-super {p0}, Lojv;->hp()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lifo;->k:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Lifo;->e:Lwyx;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    iget-object v0, p0, Lifo;->i:Lqhw;

    .line 18
    .line 19
    sget-object v3, Lifu;->a:Lifu;

    .line 20
    .line 21
    iget-object v4, p0, Lifo;->e:Lwyx;

    .line 22
    .line 23
    iget v5, p0, Lifo;->f:I

    .line 24
    .line 25
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    const/4 v6, 0x2

    .line 30
    new-array v6, v6, [Ljava/lang/Object;

    .line 31
    .line 32
    aput-object v4, v6, v2

    .line 33
    .line 34
    aput-object v5, v6, v1

    .line 35
    .line 36
    invoke-interface {v0, v3, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    sget-object v0, Lifo;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    const/16 v3, 0x107

    .line 49
    .line 50
    const-string v4, "LanguagePromoExtension.java"

    .line 51
    .line 52
    const-string v5, "com/google/android/apps/inputmethod/libs/languagepromo/LanguagePromoExtension"

    .line 53
    .line 54
    const-string v6, "hideSuggestedLanguagesChips"

    .line 55
    .line 56
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Lxhd;

    .line 61
    .line 62
    const-string v3, "The chips were requested to be shown, but were not shown actually."

    .line 63
    .line 64
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    :goto_0
    iput-boolean v2, p0, Lifo;->k:Z

    .line 68
    .line 69
    :cond_1
    iget-object v0, p0, Lifo;->d:Lpgl;

    .line 70
    .line 71
    if-eqz v0, :cond_2

    .line 72
    .line 73
    invoke-virtual {v0}, Lpgl;->j()V

    .line 74
    .line 75
    .line 76
    const/4 v0, 0x0

    .line 77
    iput-object v0, p0, Lifo;->d:Lpgl;

    .line 78
    .line 79
    :cond_2
    sget-object p0, Lrbl;->p:Lrbl;

    .line 80
    .line 81
    invoke-static {p0, v1}, Lrbf;->c(Lrbl;Z)V

    .line 82
    .line 83
    .line 84
    return-void
.end method
