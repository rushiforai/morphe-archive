.class public final Lnwo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnwn;


# static fields
.field public static final b:Lxhg;


# instance fields
.field private final A:Legj;

.field private final B:Legj;

.field private final C:Landroid/view/View;

.field private final D:Landroid/widget/TextView;

.field private E:Z

.field private final F:Z

.field private final G:Lnsy;

.field private final H:Ljava/util/function/Supplier;

.field private final I:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;

.field private J:Lnwk;

.field private final K:Lnvy;

.field private L:Landroid/graphics/Rect;

.field private M:Landroid/graphics/Rect;

.field public final c:Ljava/util/concurrent/atomic/AtomicReference;

.field public final d:Landroid/content/Context;

.field public final e:Lqhw;

.field public final f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public final g:Landroid/view/View;

.field public final h:Landroid/widget/TextView;

.field public final i:Landroid/view/ViewGroup;

.field public final j:Landroid/widget/ImageView;

.field public final k:Landroid/widget/ViewSwitcher;

.field public final l:Landroid/widget/ImageView;

.field public final m:Lnvu;

.field public final n:Lnvo;

.field public o:Lreh;

.field public p:Lnsu;

.field public q:Ljava/lang/String;

.field public final r:Lnwi;

.field public final s:Lnwj;

.field private final t:Lqpl;

.field private final u:Lorg;

.field private final v:Lorg;

.field private final w:Lntb;

.field private final x:Lcdh;

.field private final y:Landroid/widget/TextView;

.field private final z:Landroid/widget/ImageView;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionUiControllerImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnwo;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lnwj;Ljat;Lcdh;Landroid/view/ViewGroup;Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;Lnvw;Lnvy;Lntb;Lnwl;)V
    .locals 14

    move-object/from16 v11, p6

    move-object/from16 v12, p7

    move-object/from16 v6, p11

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lhod;

    const/4 v2, 0x5

    invoke-direct {v0, p0, v2}, Lhod;-><init>(Ljava/lang/Object;I)V

    iput-object v0, p0, Lnwo;->t:Lqpl;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    sget-object v2, Lxuf;->a:Lxuf;

    invoke-direct {v0, v2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    iput-object v0, p0, Lnwo;->c:Ljava/util/concurrent/atomic/AtomicReference;

    new-instance v0, Lorg;

    new-instance v2, Lnme;

    const/16 v3, 0x9

    .line 2
    invoke-direct {v2, p0, v3}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 3
    sget-object v13, Lnqi;->b:Lnqi;

    invoke-direct {v0, v2, v13}, Lorg;-><init>(Ljava/lang/Runnable;Lycf;)V

    iput-object v0, p0, Lnwo;->u:Lorg;

    .line 4
    sget-object v0, Lnsu;->a:Lnsu;

    iput-object v0, p0, Lnwo;->p:Lnsu;

    const-string v0, ""

    iput-object v0, p0, Lnwo;->q:Ljava/lang/String;

    iput-object p1, p0, Lnwo;->d:Landroid/content/Context;

    move-object/from16 v2, p2

    iput-object v2, p0, Lnwo;->e:Lqhw;

    move-object/from16 v5, p10

    iput-object v5, p0, Lnwo;->w:Lntb;

    iget-object v0, v6, Lnwl;->a:Lnvu;

    iput-object v0, p0, Lnwo;->m:Lnvu;

    iget-object v0, v6, Lnwl;->e:Lnvo;

    iput-object v0, p0, Lnwo;->n:Lnvo;

    iget-boolean v0, v6, Lnwl;->d:Z

    iput-boolean v0, p0, Lnwo;->F:Z

    if-eqz v12, :cond_0

    .line 5
    sget-object v0, Lnwk;->b:Lnwk;

    goto :goto_0

    :cond_0
    sget-object v0, Lnwk;->a:Lnwk;

    :goto_0
    iput-object v0, p0, Lnwo;->J:Lnwk;

    new-instance v0, Lnwi;

    new-instance v8, Lnme;

    const/16 v3, 0xa

    .line 6
    invoke-direct {v8, p0, v3}, Lnme;-><init>(Ljava/lang/Object;I)V

    iget-object v9, p0, Lnwo;->J:Lnwk;

    new-instance v10, Ljsg;

    const/16 v3, 0xe

    invoke-direct {v10, p0, v3}, Ljsg;-><init>(Ljava/lang/Object;I)V

    move-object v1, p1

    move-object/from16 v3, p4

    move-object/from16 v7, p5

    move-object/from16 v4, p8

    invoke-direct/range {v0 .. v10}, Lnwi;-><init>(Landroid/content/Context;Lqhw;Ljat;Lnvw;Lntb;Lnwl;Lcdh;Ljava/lang/Runnable;Lnwk;Lwsj;)V

    iput-object v0, p0, Lnwo;->r:Lnwi;

    .line 7
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    move-result-object v2

    iget-object v0, v0, Lnwi;->g:Lreh;

    iput-object v0, p0, Lnwo;->o:Lreh;

    move-object/from16 v0, p3

    iput-object v0, p0, Lnwo;->s:Lnwj;

    iput-object v7, p0, Lnwo;->x:Lcdh;

    new-instance v0, Lnsy;

    .line 8
    invoke-direct {v0, p1}, Lnsy;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lnwo;->G:Lnsy;

    iput-object v12, p0, Lnwo;->I:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;

    move-object/from16 v0, p9

    iput-object v0, p0, Lnwo;->K:Lnvy;

    iget-object v0, v6, Lnwl;->h:Ljava/util/function/Supplier;

    iput-object v0, p0, Lnwo;->H:Ljava/util/function/Supplier;

    new-instance v0, Lorg;

    new-instance v3, Lnme;

    const/16 v4, 0xb

    .line 9
    invoke-direct {v3, p0, v4}, Lnme;-><init>(Ljava/lang/Object;I)V

    invoke-direct {v0, v3, v13}, Lorg;-><init>(Ljava/lang/Runnable;Lycf;)V

    iput-object v0, p0, Lnwo;->v:Lorg;

    const v0, 0x7f0b01e6

    .line 10
    invoke-virtual {v11, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/view/ViewGroup;

    if-nez v3, :cond_1

    const v3, 0x7f0e007e

    .line 11
    invoke-virtual {v2, v3, v11}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 12
    invoke-static {v11, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    move-object v3, v0

    check-cast v3, Landroid/view/ViewGroup;

    :cond_1
    iput-object v3, p0, Lnwo;->i:Landroid/view/ViewGroup;

    const v0, 0x7f0b0135

    .line 13
    invoke-static {v3, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    iput-object v0, p0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    const v0, 0x7f0b06c8

    .line 14
    invoke-static {v3, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/ImageView;

    iput-object v0, p0, Lnwo;->j:Landroid/widget/ImageView;

    const v0, 0x7f0b06c9

    .line 15
    invoke-static {v3, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lnwo;->g:Landroid/view/View;

    const v0, 0x7f0b074c

    .line 16
    invoke-static {v3, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/ViewSwitcher;

    iput-object v0, p0, Lnwo;->k:Landroid/widget/ViewSwitcher;

    const v0, 0x7f0b0751

    .line 17
    invoke-static {v3, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/TextView;

    iput-object v0, p0, Lnwo;->y:Landroid/widget/TextView;

    const v0, 0x7f0b0753

    .line 18
    invoke-static {v3, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/TextView;

    iput-object v0, p0, Lnwo;->h:Landroid/widget/TextView;

    const v0, 0x7f0b0750

    .line 19
    invoke-static {v3, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/ImageView;

    iput-object v0, p0, Lnwo;->z:Landroid/widget/ImageView;

    const v4, 0x7f0b074a

    .line 20
    invoke-static {v3, v4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v4

    check-cast v4, Landroid/widget/ImageView;

    iput-object v4, p0, Lnwo;->l:Landroid/widget/ImageView;

    new-instance v5, Legj;

    .line 21
    invoke-direct {v5, v4}, Legk;-><init>(Landroid/widget/ImageView;)V

    iput-object v5, p0, Lnwo;->B:Legj;

    new-instance v5, Legj;

    .line 22
    invoke-direct {v5, v0}, Legk;-><init>(Landroid/widget/ImageView;)V

    iput-object v5, p0, Lnwo;->A:Legj;

    const v5, 0x7f0b074e

    .line 23
    invoke-static {v3, v5}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v5

    iput-object v5, p0, Lnwo;->C:Landroid/view/View;

    const v5, 0x7f0b074d

    .line 24
    invoke-static {v3, v5}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v5

    check-cast v5, Landroid/widget/TextView;

    iput-object v5, p0, Lnwo;->D:Landroid/widget/TextView;

    const p0, 0x7f0b0273

    .line 25
    invoke-static {v3, p0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object p0

    check-cast p0, Landroid/view/ViewGroup;

    const v5, 0x7f0b026a

    .line 26
    invoke-virtual {p0, v5}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    move-result-object v5

    check-cast v5, Landroid/widget/TextView;

    if-nez v5, :cond_2

    const v5, 0x7f0e00c6

    const/4 v7, 0x1

    .line 27
    invoke-virtual {v2, v5, p0, v7}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    :cond_2
    const p0, 0x7f0b0266

    .line 28
    invoke-static {v3, p0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object p0

    instance-of v2, p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/resource/ContentSuggestionBodyContainer;

    if-eqz v2, :cond_4

    .line 29
    check-cast p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/resource/ContentSuggestionBodyContainer;

    iget-object v2, v6, Lnwl;->e:Lnvo;

    iget v2, v2, Lnvo;->d:I

    if-lez v2, :cond_3

    iput v2, p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/resource/ContentSuggestionBodyContainer;->a:I

    goto :goto_1

    :cond_3
    const/4 v2, -0x1

    .line 30
    iput v2, p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/resource/ContentSuggestionBodyContainer;->a:I

    .line 31
    :goto_1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/contentsuggestion/resource/ContentSuggestionBodyContainer;->getWidth()I

    move-result v2

    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/contentsuggestion/resource/ContentSuggestionBodyContainer;->a(I)V

    .line 32
    :cond_4
    invoke-static {v0, v4}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    move-result-object p0

    .line 33
    invoke-static {p1, p0}, Lnsx;->i(Landroid/content/Context;Lwyx;)V

    return-void
.end method

.method private final i()V
    .locals 1

    .line 1
    iget-object p0, p0, Lnwo;->k:Landroid/widget/ViewSwitcher;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Landroid/widget/ViewSwitcher;->setVisibility(I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method private final j()Z
    .locals 4

    .line 1
    iget-object v0, p0, Lnwo;->H:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lj$/time/Duration;

    .line 8
    .line 9
    invoke-static {v0}, La;->S(Lj$/time/Duration;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Lnwo;->v:Lorg;

    .line 16
    .line 17
    invoke-virtual {v1}, Lorg;->a()V

    .line 18
    .line 19
    .line 20
    iget-object v2, p0, Lnwo;->C:Landroid/view/View;

    .line 21
    .line 22
    const/16 v3, 0x8

    .line 23
    .line 24
    invoke-virtual {v2, v3}, Landroid/view/View;->setVisibility(I)V

    .line 25
    .line 26
    .line 27
    iget-object v2, p0, Lnwo;->D:Landroid/widget/TextView;

    .line 28
    .line 29
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setVisibility(I)V

    .line 30
    .line 31
    .line 32
    iget-object p0, p0, Lnwo;->x:Lcdh;

    .line 33
    .line 34
    sget-object v2, Lcdb;->c:Lcdb;

    .line 35
    .line 36
    invoke-virtual {v1, p0, v2, v0}, Lorg;->c(Lcdh;Lcdb;Lj$/time/Duration;)V

    .line 37
    .line 38
    .line 39
    const/4 p0, 0x1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const/4 p0, 0x0

    .line 42
    :goto_0
    return p0
.end method

.method private final k(I)V
    .locals 6

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    if-eq p1, v2, :cond_0

    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    move v3, v1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    move v3, v2

    .line 13
    :goto_0
    iget-object v4, p0, Lnwo;->k:Landroid/widget/ViewSwitcher;

    .line 14
    .line 15
    invoke-virtual {v4}, Landroid/widget/ViewSwitcher;->getDisplayedChild()I

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    if-eq v5, v3, :cond_1

    .line 20
    .line 21
    invoke-virtual {v4, v3}, Landroid/widget/ViewSwitcher;->setDisplayedChild(I)V

    .line 22
    .line 23
    .line 24
    :cond_1
    if-eqz p1, :cond_4

    .line 25
    .line 26
    if-eq p1, v2, :cond_3

    .line 27
    .line 28
    if-eq p1, v0, :cond_2

    .line 29
    .line 30
    iget-object p1, p0, Lnwo;->d:Landroid/content/Context;

    .line 31
    .line 32
    iget-object v0, p0, Lnwo;->A:Legj;

    .line 33
    .line 34
    invoke-static {p1}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    invoke-virtual {v1, v0}, Lduw;->l(Legn;)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Lnwo;->B:Legj;

    .line 42
    .line 43
    invoke-static {p1}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-virtual {p1, p0}, Lduw;->l(Legn;)V

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_2
    iget-object p1, p0, Lnwo;->C:Landroid/view/View;

    .line 52
    .line 53
    const/16 v0, 0x8

    .line 54
    .line 55
    invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 56
    .line 57
    .line 58
    iget-object p1, p0, Lnwo;->D:Landroid/widget/TextView;

    .line 59
    .line 60
    invoke-virtual {p1, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 61
    .line 62
    .line 63
    iget-object p0, p0, Lnwo;->d:Landroid/content/Context;

    .line 64
    .line 65
    const v0, 0x7f140833

    .line 66
    .line 67
    .line 68
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_3
    invoke-direct {p0}, Lnwo;->j()Z

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    if-nez p1, :cond_5

    .line 81
    .line 82
    invoke-virtual {p0}, Lnwo;->h()V

    .line 83
    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_4
    iget-object p1, p0, Lnwo;->y:Landroid/widget/TextView;

    .line 87
    .line 88
    iget-object v0, p0, Lnwo;->d:Landroid/content/Context;

    .line 89
    .line 90
    const v2, 0x7f14171c

    .line 91
    .line 92
    .line 93
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v2

    .line 97
    invoke-virtual {p1, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 98
    .line 99
    .line 100
    iget-object p1, p0, Lnwo;->z:Landroid/widget/ImageView;

    .line 101
    .line 102
    invoke-virtual {p1, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 103
    .line 104
    .line 105
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    const v1, 0x7f0803c2

    .line 110
    .line 111
    .line 112
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    invoke-virtual {p1, v1}, Lduw;->g(Ljava/lang/Integer;)Ldut;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    iget-object v1, p0, Lnwo;->A:Legj;

    .line 121
    .line 122
    invoke-virtual {p1, v1}, Ldut;->t(Legn;)V

    .line 123
    .line 124
    .line 125
    iget-object p0, p0, Lnwo;->B:Legj;

    .line 126
    .line 127
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    invoke-virtual {p1, p0}, Lduw;->l(Legn;)V

    .line 132
    .line 133
    .line 134
    :cond_5
    :goto_1
    return-void
.end method


# virtual methods
.method public final a(Lxuf;)V
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    iget-object v2, v1, Lnwo;->x:Lcdh;

    .line 6
    .line 7
    invoke-interface {v2}, Lcdh;->M()Lcdc;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    iget-object v3, v3, Lcdc;->c:Lcdb;

    .line 12
    .line 13
    sget-object v4, Lcdb;->c:Lcdb;

    .line 14
    .line 15
    invoke-virtual {v3, v4}, Lcdb;->a(Lcdb;)Z

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-nez v3, :cond_0

    .line 20
    .line 21
    sget-object v0, Lnwo;->b:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const/16 v1, 0x2ae

    .line 30
    .line 31
    const-string v2, "ContentSuggestionUiControllerImpl.java"

    .line 32
    .line 33
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionUiControllerImpl"

    .line 34
    .line 35
    const-string v4, "changeUiState"

    .line 36
    .line 37
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Lxhd;

    .line 42
    .line 43
    const-string v1, "Attempted to change UI state on inactive keyboard"

    .line 44
    .line 45
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    return-void

    .line 49
    :cond_0
    iget-object v3, v1, Lnwo;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 50
    .line 51
    invoke-virtual {v3, v0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    check-cast v3, Lxuf;

    .line 56
    .line 57
    sget-object v5, Lxuf;->d:Lxuf;

    .line 58
    .line 59
    iget-object v6, v1, Lnwo;->u:Lorg;

    .line 60
    .line 61
    if-ne v0, v5, :cond_1

    .line 62
    .line 63
    sget-object v7, Lnsq;->a:Lj$/time/Duration;

    .line 64
    .line 65
    invoke-virtual {v6, v2, v4, v7}, Lorg;->c(Lcdh;Lcdb;Lj$/time/Duration;)V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    invoke-virtual {v6}, Lorg;->a()V

    .line 70
    .line 71
    .line 72
    :goto_0
    iget-object v2, v1, Lnwo;->v:Lorg;

    .line 73
    .line 74
    invoke-virtual {v2}, Lorg;->a()V

    .line 75
    .line 76
    .line 77
    if-ne v3, v0, :cond_2

    .line 78
    .line 79
    if-eq v0, v5, :cond_2

    .line 80
    .line 81
    sget-object v2, Lxuf;->c:Lxuf;

    .line 82
    .line 83
    if-ne v0, v2, :cond_11

    .line 84
    .line 85
    invoke-direct {v1}, Lnwo;->j()Z

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :cond_2
    iget-object v2, v1, Lnwo;->k:Landroid/widget/ViewSwitcher;

    .line 90
    .line 91
    const/16 v3, 0x8

    .line 92
    .line 93
    invoke-virtual {v2, v3}, Landroid/widget/ViewSwitcher;->setVisibility(I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v0}, Lxuf;->ordinal()I

    .line 97
    .line 98
    .line 99
    move-result v0

    .line 100
    const/4 v5, 0x1

    .line 101
    const/4 v6, 0x4

    .line 102
    const/4 v7, 0x0

    .line 103
    packed-switch v0, :pswitch_data_0

    .line 104
    .line 105
    .line 106
    return-void

    .line 107
    :pswitch_0
    sget-boolean v0, Lmqs;->a:Z

    .line 108
    .line 109
    if-nez v0, :cond_3

    .line 110
    .line 111
    iget-object v0, v1, Lnwo;->s:Lnwj;

    .line 112
    .line 113
    iget-object v0, v0, Lnwj;->c:Lmrd;

    .line 114
    .line 115
    const v3, 0x7f14007e

    .line 116
    .line 117
    .line 118
    invoke-interface {v0, v3}, Lmrd;->a(I)Lycb;

    .line 119
    .line 120
    .line 121
    :cond_3
    invoke-direct {v1, v6}, Lnwo;->k(I)V

    .line 122
    .line 123
    .line 124
    iget-object v0, v1, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 125
    .line 126
    invoke-virtual {v0, v7}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 127
    .line 128
    .line 129
    iget-object v0, v1, Lnwo;->o:Lreh;

    .line 130
    .line 131
    invoke-virtual {v0}, Lreh;->X()Z

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    xor-int/lit8 v3, v0, 0x1

    .line 136
    .line 137
    const-string v8, "BindingAdapter unexpectedly empty"

    .line 138
    .line 139
    invoke-static {v3, v8}, Lskj;->j(ZLjava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    if-nez v0, :cond_11

    .line 143
    .line 144
    iget-object v0, v1, Lnwo;->r:Lnwi;

    .line 145
    .line 146
    iget-object v1, v0, Lnwi;->g:Lreh;

    .line 147
    .line 148
    invoke-virtual {v1}, Lreh;->A()Lwyx;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    iget-object v0, v0, Lnwi;->p:Ljat;

    .line 153
    .line 154
    iget-object v3, v0, Ljat;->a:Lqhw;

    .line 155
    .line 156
    sget-object v8, Lgyn;->A:Lgyn;

    .line 157
    .line 158
    new-array v9, v5, [Ljava/lang/Object;

    .line 159
    .line 160
    aput-object v1, v9, v7

    .line 161
    .line 162
    invoke-interface {v3, v8, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 166
    .line 167
    .line 168
    move-result v8

    .line 169
    if-nez v8, :cond_11

    .line 170
    .line 171
    sget-object v8, Lnss;->c:Lnss;

    .line 172
    .line 173
    invoke-static {v1, v8}, Ljat;->a(Lwyx;Lnss;)J

    .line 174
    .line 175
    .line 176
    move-result-wide v9

    .line 177
    sget-object v11, Lnss;->d:Lnss;

    .line 178
    .line 179
    invoke-static {v1, v11}, Ljat;->a(Lwyx;Lnss;)J

    .line 180
    .line 181
    .line 182
    move-result-wide v12

    .line 183
    sget-object v14, Lnss;->e:Lnss;

    .line 184
    .line 185
    invoke-static {v1, v14}, Ljat;->a(Lwyx;Lnss;)J

    .line 186
    .line 187
    .line 188
    move-result-wide v15

    .line 189
    const/16 p1, 0x2

    .line 190
    .line 191
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 192
    .line 193
    .line 194
    move-result-object v4

    .line 195
    const/16 v17, 0x3

    .line 196
    .line 197
    new-instance v2, Lipi;

    .line 198
    .line 199
    move/from16 v18, v5

    .line 200
    .line 201
    const/4 v5, 0x6

    .line 202
    invoke-direct {v2, v5}, Lipi;-><init>(I)V

    .line 203
    .line 204
    .line 205
    invoke-interface {v4, v2}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 206
    .line 207
    .line 208
    move-result v2

    .line 209
    sget-object v4, Lnwc;->b:Lnwc;

    .line 210
    .line 211
    move/from16 v19, v6

    .line 212
    .line 213
    iget-object v6, v0, Ljat;->d:Landroid/view/inputmethod/EditorInfo;

    .line 214
    .line 215
    if-eqz v6, :cond_4

    .line 216
    .line 217
    invoke-static {v6}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v6

    .line 221
    goto :goto_1

    .line 222
    :cond_4
    const/4 v6, 0x0

    .line 223
    :goto_1
    invoke-virtual {v1, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v1

    .line 227
    check-cast v1, Lnxc;

    .line 228
    .line 229
    move/from16 v20, v7

    .line 230
    .line 231
    invoke-virtual {v1}, Lnxc;->a()Lnxb;

    .line 232
    .line 233
    .line 234
    move-result-object v7

    .line 235
    sget-object v5, Lnxb;->a:Lnxb;

    .line 236
    .line 237
    if-eq v7, v5, :cond_5

    .line 238
    .line 239
    sget-object v1, Lxug;->c:Lxug;

    .line 240
    .line 241
    goto :goto_2

    .line 242
    :cond_5
    invoke-virtual {v1}, Lnxc;->d()Lnst;

    .line 243
    .line 244
    .line 245
    move-result-object v1

    .line 246
    iget-object v1, v1, Lnst;->b:Lnss;

    .line 247
    .line 248
    if-eq v1, v8, :cond_6

    .line 249
    .line 250
    if-eq v1, v11, :cond_6

    .line 251
    .line 252
    if-eq v1, v14, :cond_6

    .line 253
    .line 254
    sget-object v1, Lxug;->c:Lxug;

    .line 255
    .line 256
    goto :goto_2

    .line 257
    :cond_6
    sget-object v1, Lxug;->b:Lxug;

    .line 258
    .line 259
    :goto_2
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 260
    .line 261
    .line 262
    move-result-object v5

    .line 263
    const/4 v7, 0x6

    .line 264
    new-array v7, v7, [Ljava/lang/Object;

    .line 265
    .line 266
    aput-object v5, v7, p1

    .line 267
    .line 268
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 269
    .line 270
    .line 271
    move-result-object v5

    .line 272
    aput-object v5, v7, v17

    .line 273
    .line 274
    invoke-static/range {v15 .. v16}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 275
    .line 276
    .line 277
    move-result-object v5

    .line 278
    aput-object v5, v7, v19

    .line 279
    .line 280
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 281
    .line 282
    .line 283
    move-result-object v2

    .line 284
    aput-object v6, v7, v20

    .line 285
    .line 286
    aput-object v1, v7, v18

    .line 287
    .line 288
    const/4 v1, 0x5

    .line 289
    aput-object v2, v7, v1

    .line 290
    .line 291
    invoke-interface {v3, v4, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 292
    .line 293
    .line 294
    add-long/2addr v9, v12

    .line 295
    add-long/2addr v9, v15

    .line 296
    const-wide/16 v1, 0x0

    .line 297
    .line 298
    cmp-long v1, v9, v1

    .line 299
    .line 300
    if-lez v1, :cond_7

    .line 301
    .line 302
    iget-object v1, v0, Ljat;->b:Lqib;

    .line 303
    .line 304
    if-eqz v1, :cond_9

    .line 305
    .line 306
    sget-object v2, Lgyr;->D:Lgyr;

    .line 307
    .line 308
    invoke-interface {v1, v2}, Lqib;->c(Lqif;)V

    .line 309
    .line 310
    .line 311
    goto :goto_3

    .line 312
    :cond_7
    iget-object v1, v0, Ljat;->c:Lqib;

    .line 313
    .line 314
    if-eqz v1, :cond_8

    .line 315
    .line 316
    sget-object v2, Lgyr;->E:Lgyr;

    .line 317
    .line 318
    invoke-interface {v1, v2}, Lqib;->c(Lqif;)V

    .line 319
    .line 320
    .line 321
    goto :goto_3

    .line 322
    :cond_8
    iget-object v1, v0, Ljat;->b:Lqib;

    .line 323
    .line 324
    if-eqz v1, :cond_9

    .line 325
    .line 326
    sget-object v2, Lgyr;->D:Lgyr;

    .line 327
    .line 328
    invoke-interface {v1, v2}, Lqib;->c(Lqif;)V

    .line 329
    .line 330
    .line 331
    :cond_9
    :goto_3
    const/4 v1, 0x0

    .line 332
    iput-object v1, v0, Ljat;->b:Lqib;

    .line 333
    .line 334
    return-void

    .line 335
    :pswitch_1
    move/from16 v18, v5

    .line 336
    .line 337
    move/from16 v19, v6

    .line 338
    .line 339
    move/from16 v20, v7

    .line 340
    .line 341
    iget-object v0, v1, Lnwo;->G:Lnsy;

    .line 342
    .line 343
    iget-object v0, v0, Lnsy;->b:Landroid/net/ConnectivityManager;

    .line 344
    .line 345
    invoke-virtual {v0}, Landroid/net/ConnectivityManager;->getActiveNetwork()Landroid/net/Network;

    .line 346
    .line 347
    .line 348
    move-result-object v2

    .line 349
    if-eqz v2, :cond_a

    .line 350
    .line 351
    :try_start_0
    invoke-virtual {v0, v2}, Landroid/net/ConnectivityManager;->getNetworkCapabilities(Landroid/net/Network;)Landroid/net/NetworkCapabilities;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    if-eqz v0, :cond_a

    .line 356
    .line 357
    const/16 v2, 0xc

    .line 358
    .line 359
    invoke-virtual {v0, v2}, Landroid/net/NetworkCapabilities;->hasCapability(I)Z

    .line 360
    .line 361
    .line 362
    move-result v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 363
    if-eqz v0, :cond_a

    .line 364
    .line 365
    move/from16 v0, v18

    .line 366
    .line 367
    goto :goto_4

    .line 368
    :catch_0
    move-exception v0

    .line 369
    move-object v10, v0

    .line 370
    sget-object v0, Lnsy;->a:Lxhg;

    .line 371
    .line 372
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 373
    .line 374
    .line 375
    move-result-object v4

    .line 376
    const/16 v8, 0x2d

    .line 377
    .line 378
    const-string v9, "EmojiKitchenNetworkManager.java"

    .line 379
    .line 380
    const-string v5, "Failed to get network state."

    .line 381
    .line 382
    const-string v6, "com/google/android/libraries/inputmethod/contentsuggestion/common/EmojiKitchenNetworkManager"

    .line 383
    .line 384
    const-string v7, "isNetworkConnected"

    .line 385
    .line 386
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 387
    .line 388
    .line 389
    :cond_a
    move/from16 v0, v20

    .line 390
    .line 391
    :goto_4
    sget-boolean v2, Lmqs;->a:Z

    .line 392
    .line 393
    const v4, 0x7f14042a

    .line 394
    .line 395
    .line 396
    const v5, 0x7f140aed

    .line 397
    .line 398
    .line 399
    if-nez v2, :cond_b

    .line 400
    .line 401
    iget-object v2, v1, Lnwo;->s:Lnwj;

    .line 402
    .line 403
    iget-object v2, v2, Lnwj;->c:Lmrd;

    .line 404
    .line 405
    invoke-interface {v2, v5}, Lmrd;->a(I)Lycb;

    .line 406
    .line 407
    .line 408
    if-nez v0, :cond_b

    .line 409
    .line 410
    invoke-interface {v2, v4}, Lmrd;->a(I)Lycb;

    .line 411
    .line 412
    .line 413
    :cond_b
    iget-object v2, v1, Lnwo;->h:Landroid/widget/TextView;

    .line 414
    .line 415
    move/from16 v6, v20

    .line 416
    .line 417
    invoke-virtual {v2, v6}, Landroid/widget/TextView;->setVisibility(I)V

    .line 418
    .line 419
    .line 420
    iget-object v2, v1, Lnwo;->g:Landroid/view/View;

    .line 421
    .line 422
    invoke-virtual {v2, v3}, Landroid/view/View;->setVisibility(I)V

    .line 423
    .line 424
    .line 425
    iget-object v2, v1, Lnwo;->z:Landroid/widget/ImageView;

    .line 426
    .line 427
    invoke-virtual {v2, v3}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 428
    .line 429
    .line 430
    iget-object v2, v1, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 431
    .line 432
    move/from16 v3, v19

    .line 433
    .line 434
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 435
    .line 436
    .line 437
    iget-object v2, v1, Lnwo;->r:Lnwi;

    .line 438
    .line 439
    invoke-virtual {v2}, Lnwi;->b()V

    .line 440
    .line 441
    .line 442
    iget-object v2, v1, Lnwo;->y:Landroid/widget/TextView;

    .line 443
    .line 444
    iget-object v6, v1, Lnwo;->d:Landroid/content/Context;

    .line 445
    .line 446
    move/from16 v7, v18

    .line 447
    .line 448
    if-ne v7, v0, :cond_c

    .line 449
    .line 450
    move v4, v5

    .line 451
    :cond_c
    invoke-virtual {v6, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 456
    .line 457
    .line 458
    invoke-direct {v1, v3}, Lnwo;->k(I)V

    .line 459
    .line 460
    .line 461
    invoke-direct {v1}, Lnwo;->i()V

    .line 462
    .line 463
    .line 464
    return-void

    .line 465
    :pswitch_2
    const/16 v17, 0x3

    .line 466
    .line 467
    sget-boolean v0, Lmqs;->a:Z

    .line 468
    .line 469
    if-nez v0, :cond_d

    .line 470
    .line 471
    iget-object v0, v1, Lnwo;->s:Lnwj;

    .line 472
    .line 473
    iget-object v0, v0, Lnwj;->c:Lmrd;

    .line 474
    .line 475
    const v2, 0x7f140832

    .line 476
    .line 477
    .line 478
    invoke-interface {v0, v2}, Lmrd;->a(I)Lycb;

    .line 479
    .line 480
    .line 481
    :cond_d
    iget-object v0, v1, Lnwo;->h:Landroid/widget/TextView;

    .line 482
    .line 483
    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setVisibility(I)V

    .line 484
    .line 485
    .line 486
    iget-object v0, v1, Lnwo;->g:Landroid/view/View;

    .line 487
    .line 488
    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    .line 489
    .line 490
    .line 491
    iget-object v0, v1, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 492
    .line 493
    const/4 v2, 0x4

    .line 494
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 495
    .line 496
    .line 497
    iget-object v0, v1, Lnwo;->r:Lnwi;

    .line 498
    .line 499
    invoke-virtual {v0}, Lnwi;->b()V

    .line 500
    .line 501
    .line 502
    move/from16 v0, v17

    .line 503
    .line 504
    invoke-direct {v1, v0}, Lnwo;->k(I)V

    .line 505
    .line 506
    .line 507
    invoke-direct {v1}, Lnwo;->i()V

    .line 508
    .line 509
    .line 510
    return-void

    .line 511
    :pswitch_3
    move v2, v6

    .line 512
    const/16 p1, 0x2

    .line 513
    .line 514
    iget-object v0, v1, Lnwo;->h:Landroid/widget/TextView;

    .line 515
    .line 516
    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setVisibility(I)V

    .line 517
    .line 518
    .line 519
    iget-object v0, v1, Lnwo;->g:Landroid/view/View;

    .line 520
    .line 521
    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    .line 522
    .line 523
    .line 524
    iget-object v0, v1, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 525
    .line 526
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 527
    .line 528
    .line 529
    move/from16 v0, p1

    .line 530
    .line 531
    invoke-direct {v1, v0}, Lnwo;->k(I)V

    .line 532
    .line 533
    .line 534
    invoke-direct {v1}, Lnwo;->i()V

    .line 535
    .line 536
    .line 537
    return-void

    .line 538
    :pswitch_4
    move v2, v6

    .line 539
    iget-object v0, v1, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 540
    .line 541
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 542
    .line 543
    .line 544
    iget-object v0, v1, Lnwo;->r:Lnwi;

    .line 545
    .line 546
    invoke-virtual {v0}, Lnwi;->b()V

    .line 547
    .line 548
    .line 549
    iget-object v0, v1, Lnwo;->K:Lnvy;

    .line 550
    .line 551
    move-object v2, v0

    .line 552
    check-cast v2, Ljba;

    .line 553
    .line 554
    iget-object v3, v2, Ljba;->p:Lqhw;

    .line 555
    .line 556
    sget-object v4, Lgyr;->O:Lgyr;

    .line 557
    .line 558
    invoke-interface {v3, v4}, Lqhw;->e(Lqif;)Lqib;

    .line 559
    .line 560
    .line 561
    move-result-object v5

    .line 562
    iget-object v4, v2, Ljba;->r:Ldis;

    .line 563
    .line 564
    invoke-virtual {v4}, Ldis;->o()Ljava/lang/String;

    .line 565
    .line 566
    .line 567
    move-result-object v6

    .line 568
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 569
    .line 570
    .line 571
    move-result v7

    .line 572
    const/16 v8, 0x9

    .line 573
    .line 574
    if-eqz v7, :cond_e

    .line 575
    .line 576
    sget-object v6, Lxed;->a:Lwyx;

    .line 577
    .line 578
    invoke-static {v6}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 579
    .line 580
    .line 581
    move-result-object v6

    .line 582
    goto :goto_5

    .line 583
    :cond_e
    sget-object v7, Lgyr;->I:Lgyr;

    .line 584
    .line 585
    invoke-interface {v3, v7}, Lqhw;->e(Lqif;)Lqib;

    .line 586
    .line 587
    .line 588
    move-result-object v7

    .line 589
    iget-object v9, v2, Ljba;->j:Lizz;

    .line 590
    .line 591
    sget-object v10, Ljba;->a:Lomh;

    .line 592
    .line 593
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 594
    .line 595
    .line 596
    move-result-object v10

    .line 597
    check-cast v10, Ljava/lang/Long;

    .line 598
    .line 599
    invoke-virtual {v10}, Ljava/lang/Long;->intValue()I

    .line 600
    .line 601
    .line 602
    move-result v10

    .line 603
    sget-object v11, Ljba;->b:Lomh;

    .line 604
    .line 605
    invoke-interface {v11}, Lomh;->g()Ljava/lang/Object;

    .line 606
    .line 607
    .line 608
    move-result-object v11

    .line 609
    check-cast v11, Ljava/lang/Long;

    .line 610
    .line 611
    invoke-virtual {v11}, Ljava/lang/Long;->intValue()I

    .line 612
    .line 613
    .line 614
    move-result v11

    .line 615
    invoke-virtual {v9, v6, v10, v11}, Lizz;->a(Ljava/lang/String;II)Lorm;

    .line 616
    .line 617
    .line 618
    move-result-object v6

    .line 619
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    new-instance v9, Liup;

    .line 623
    .line 624
    invoke-direct {v9, v7, v8}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 625
    .line 626
    .line 627
    sget-object v7, Lyav;->a:Lyav;

    .line 628
    .line 629
    invoke-virtual {v6, v9, v7}, Lybk;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 630
    .line 631
    .line 632
    :goto_5
    move-object v7, v6

    .line 633
    sget-object v6, Lgyr;->J:Lgyr;

    .line 634
    .line 635
    invoke-interface {v3, v6}, Lqhw;->e(Lqif;)Lqib;

    .line 636
    .line 637
    .line 638
    move-result-object v6

    .line 639
    iget-object v9, v2, Ljba;->h:Lizp;

    .line 640
    .line 641
    const-string v10, "curated_ek"

    .line 642
    .line 643
    invoke-virtual {v9, v10}, Lizp;->d(Ljava/lang/String;)Lorm;

    .line 644
    .line 645
    .line 646
    move-result-object v9

    .line 647
    new-instance v10, Limw;

    .line 648
    .line 649
    const/16 v11, 0x11

    .line 650
    .line 651
    invoke-direct {v10, v11}, Limw;-><init>(I)V

    .line 652
    .line 653
    .line 654
    iget-object v11, v2, Ljba;->i:Ljava/util/concurrent/Executor;

    .line 655
    .line 656
    invoke-virtual {v9, v10, v11}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 657
    .line 658
    .line 659
    move-result-object v9

    .line 660
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 661
    .line 662
    .line 663
    new-instance v10, Liup;

    .line 664
    .line 665
    invoke-direct {v10, v6, v8}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 666
    .line 667
    .line 668
    sget-object v6, Lyav;->a:Lyav;

    .line 669
    .line 670
    invoke-virtual {v9, v10, v6}, Lybk;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 671
    .line 672
    .line 673
    sget-object v6, Ljba;->d:Lomh;

    .line 674
    .line 675
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 676
    .line 677
    .line 678
    move-result-object v6

    .line 679
    check-cast v6, Ljava/lang/Boolean;

    .line 680
    .line 681
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 682
    .line 683
    .line 684
    move-result v6

    .line 685
    if-nez v6, :cond_f

    .line 686
    .line 687
    sget-object v0, Lwpr;->a:Lwpr;

    .line 688
    .line 689
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 690
    .line 691
    .line 692
    move-result-object v0

    .line 693
    goto :goto_6

    .line 694
    :cond_f
    invoke-virtual {v4}, Ldis;->o()Ljava/lang/String;

    .line 695
    .line 696
    .line 697
    move-result-object v14

    .line 698
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 699
    .line 700
    .line 701
    move-result v4

    .line 702
    if-eqz v4, :cond_10

    .line 703
    .line 704
    sget-object v0, Lwpr;->a:Lwpr;

    .line 705
    .line 706
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 707
    .line 708
    .line 709
    move-result-object v0

    .line 710
    goto :goto_6

    .line 711
    :cond_10
    move-object/from16 v16, v11

    .line 712
    .line 713
    iget-object v11, v2, Ljba;->n:Landroid/content/Context;

    .line 714
    .line 715
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/text/BreakIterator;

    .line 716
    .line 717
    .line 718
    move-result-object v12

    .line 719
    iget-object v13, v2, Ljba;->m:Lhac;

    .line 720
    .line 721
    iget-object v4, v2, Ljba;->k:Lnwl;

    .line 722
    .line 723
    iget-boolean v15, v4, Lnwl;->c:Z

    .line 724
    .line 725
    invoke-static/range {v11 .. v16}, Lnsx;->a(Landroid/content/Context;Landroid/icu/text/BreakIterator;Loen;Ljava/lang/String;ZLjava/util/concurrent/Executor;)Lorm;

    .line 726
    .line 727
    .line 728
    move-result-object v4

    .line 729
    move-object/from16 v11, v16

    .line 730
    .line 731
    new-instance v6, Lied;

    .line 732
    .line 733
    const/16 v10, 0xb

    .line 734
    .line 735
    invoke-direct {v6, v0, v10}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 736
    .line 737
    .line 738
    invoke-virtual {v4, v6, v11}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 739
    .line 740
    .line 741
    move-result-object v0

    .line 742
    :goto_6
    sget-object v4, Lgyr;->H:Lgyr;

    .line 743
    .line 744
    invoke-interface {v3, v4}, Lqhw;->e(Lqif;)Lqib;

    .line 745
    .line 746
    .line 747
    move-result-object v3

    .line 748
    iget-object v2, v2, Ljba;->g:Lgtt;

    .line 749
    .line 750
    const/4 v4, 0x1

    .line 751
    invoke-virtual {v2, v4}, Lgtt;->e(Z)Ljava/util/List;

    .line 752
    .line 753
    .line 754
    move-result-object v2

    .line 755
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 756
    .line 757
    .line 758
    move-result-object v2

    .line 759
    const-wide/16 v12, 0xa

    .line 760
    .line 761
    invoke-interface {v2, v12, v13}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 762
    .line 763
    .line 764
    move-result-object v2

    .line 765
    new-instance v4, Ljae;

    .line 766
    .line 767
    invoke-direct {v4, v8}, Ljae;-><init>(I)V

    .line 768
    .line 769
    .line 770
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 771
    .line 772
    .line 773
    move-result-object v2

    .line 774
    new-instance v4, Ljae;

    .line 775
    .line 776
    const/16 v6, 0xa

    .line 777
    .line 778
    invoke-direct {v4, v6}, Ljae;-><init>(I)V

    .line 779
    .line 780
    .line 781
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 782
    .line 783
    .line 784
    move-result-object v2

    .line 785
    sget-object v4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 786
    .line 787
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 788
    .line 789
    .line 790
    move-result-object v2

    .line 791
    move-object v6, v2

    .line 792
    check-cast v6, Lwyx;

    .line 793
    .line 794
    invoke-interface {v3}, Lqib;->b()V

    .line 795
    .line 796
    .line 797
    const/4 v2, 0x3

    .line 798
    new-array v2, v2, [Lycb;

    .line 799
    .line 800
    const/16 v20, 0x0

    .line 801
    .line 802
    aput-object v7, v2, v20

    .line 803
    .line 804
    const/16 v18, 0x1

    .line 805
    .line 806
    aput-object v9, v2, v18

    .line 807
    .line 808
    const/4 v3, 0x2

    .line 809
    aput-object v0, v2, v3

    .line 810
    .line 811
    invoke-static {v2}, Lorm;->L([Lycb;)Llut;

    .line 812
    .line 813
    .line 814
    move-result-object v2

    .line 815
    new-instance v4, Ljaz;

    .line 816
    .line 817
    const/4 v10, 0x0

    .line 818
    move-object v8, v9

    .line 819
    move-object v9, v0

    .line 820
    invoke-direct/range {v4 .. v10}, Ljaz;-><init>(Lqib;Lwyx;Lorm;Lorm;Lorm;I)V

    .line 821
    .line 822
    .line 823
    invoke-virtual {v2, v4, v11}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 824
    .line 825
    .line 826
    move-result-object v0

    .line 827
    new-instance v2, Lorv;

    .line 828
    .line 829
    invoke-direct {v2}, Lorv;-><init>()V

    .line 830
    .line 831
    .line 832
    new-instance v3, Lmap;

    .line 833
    .line 834
    const/16 v4, 0xe

    .line 835
    .line 836
    invoke-direct {v3, v1, v4}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 837
    .line 838
    .line 839
    invoke-virtual {v2, v3}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 840
    .line 841
    .line 842
    new-instance v3, Lmap;

    .line 843
    .line 844
    const/16 v4, 0xf

    .line 845
    .line 846
    invoke-direct {v3, v1, v4}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 847
    .line 848
    .line 849
    invoke-virtual {v2, v3}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 850
    .line 851
    .line 852
    sget-object v3, Lnqi;->b:Lnqi;

    .line 853
    .line 854
    iput-object v3, v2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 855
    .line 856
    iget-object v1, v1, Lnwo;->x:Lcdh;

    .line 857
    .line 858
    iput-object v1, v2, Lorv;->b:Lcdh;

    .line 859
    .line 860
    sget-object v1, Lcdb;->c:Lcdb;

    .line 861
    .line 862
    iput-object v1, v2, Lorv;->c:Lcdb;

    .line 863
    .line 864
    invoke-virtual {v2}, Lorv;->a()Lorh;

    .line 865
    .line 866
    .line 867
    move-result-object v1

    .line 868
    invoke-virtual {v0, v1}, Lorm;->E(Lorh;)V

    .line 869
    .line 870
    .line 871
    :cond_11
    return-void

    .line 872
    nop

    .line 873
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_4
        :pswitch_0
    .end packed-switch
.end method

.method public final b(Ljava/lang/Object;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lnwo;->i:Landroid/view/ViewGroup;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lnwo;->n:Lnvo;

    .line 8
    .line 9
    iget-object v2, v0, Lnvo;->b:Lwsj;

    .line 10
    .line 11
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    check-cast v2, Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-nez v2, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0, p1, v1}, Lnwo;->f(Ljava/lang/Object;Z)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object v1, p0, Lnwo;->w:Lntb;

    .line 28
    .line 29
    invoke-static {v1, v0}, Lqua;->m(Lntb;Lnvo;)Lorm;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    new-instance v1, Lorv;

    .line 34
    .line 35
    invoke-direct {v1}, Lorv;-><init>()V

    .line 36
    .line 37
    .line 38
    new-instance v2, Lnwe;

    .line 39
    .line 40
    const/4 v3, 0x5

    .line 41
    const/4 v4, 0x0

    .line 42
    invoke-direct {v2, p0, p1, v3, v4}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 46
    .line 47
    .line 48
    new-instance v2, Lnwe;

    .line 49
    .line 50
    const/4 v3, 0x6

    .line 51
    invoke-direct {v2, p0, p1, v3, v4}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v1, v2}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Lnwo;->x:Lcdh;

    .line 58
    .line 59
    iput-object p0, v1, Lorv;->b:Lcdh;

    .line 60
    .line 61
    sget-object p0, Lcdb;->c:Lcdb;

    .line 62
    .line 63
    iput-object p0, v1, Lorv;->c:Lcdb;

    .line 64
    .line 65
    sget-object p0, Lnqi;->a:Lnqi;

    .line 66
    .line 67
    iput-object p0, v1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 68
    .line 69
    invoke-virtual {v1}, Lorv;->a()Lorh;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-virtual {v0, p0}, Lorm;->E(Lorh;)V

    .line 74
    .line 75
    .line 76
    :goto_0
    return-void
.end method

.method public final c()V
    .locals 3

    .line 1
    iget-object v0, p0, Lnwo;->r:Lnwi;

    .line 2
    .line 3
    invoke-virtual {v0}, Lnwi;->b()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, p0, Lnwo;->t:Lqpl;

    .line 11
    .line 12
    const-class v2, Lreo;

    .line 13
    .line 14
    invoke-virtual {v0, v1, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lnwo;->v:Lorg;

    .line 18
    .line 19
    invoke-virtual {v0}, Lorg;->a()V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lnsu;->a:Lnsu;

    .line 29
    .line 30
    iput-object v0, p0, Lnwo;->p:Lnsu;

    .line 31
    .line 32
    iget-object v0, p0, Lnwo;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 33
    .line 34
    sget-object v2, Lxuf;->a:Lxuf;

    .line 35
    .line 36
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    const/4 v0, 0x4

    .line 40
    invoke-direct {p0, v0}, Lnwo;->k(I)V

    .line 41
    .line 42
    .line 43
    iget-object p0, p0, Lnwo;->i:Landroid/view/ViewGroup;

    .line 44
    .line 45
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->setLayoutTransition(Landroid/animation/LayoutTransition;)V

    .line 46
    .line 47
    .line 48
    const/16 v0, 0x8

    .line 49
    .line 50
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 51
    .line 52
    .line 53
    return-void
.end method

.method public final close()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lnwo;->c()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lnwo;->g:Landroid/view/View;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lnwo;->h:Landroid/widget/TextView;

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lnwo;->r:Lnwi;

    .line 16
    .line 17
    invoke-virtual {p0}, Lnwi;->close()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final d(Lnsu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnwo;->p:Lnsu;

    .line 2
    .line 3
    return-void
.end method

.method public final e(Lnsv;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    invoke-static {v0}, Lskj;->d(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lnwo;->r:Lnwi;

    .line 14
    .line 15
    iget-object v1, p0, Lnwo;->x:Lcdh;

    .line 16
    .line 17
    invoke-virtual {v0, p1, v1}, Lnwi;->h(Lnsv;Lcdh;)V

    .line 18
    .line 19
    .line 20
    sget-object p1, Lxuf;->c:Lxuf;

    .line 21
    .line 22
    invoke-virtual {p0, p1}, Lnwo;->a(Lxuf;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final f(Ljava/lang/Object;Z)V
    .locals 11

    .line 1
    iget-object v0, p0, Lnwo;->I:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;

    .line 2
    .line 3
    iget-object v1, p0, Lnwo;->J:Lnwk;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v5, p0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 11
    .line 12
    invoke-virtual {v5, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 13
    .line 14
    .line 15
    sget-object v0, Lnwk;->b:Lnwk;

    .line 16
    .line 17
    iput-object v0, p0, Lnwo;->J:Lnwk;

    .line 18
    .line 19
    goto/16 :goto_0

    .line 20
    .line 21
    :cond_0
    sget-object v0, Lnwk;->a:Lnwk;

    .line 22
    .line 23
    iput-object v0, p0, Lnwo;->J:Lnwk;

    .line 24
    .line 25
    iget-boolean v0, p0, Lnwo;->F:Z

    .line 26
    .line 27
    if-eqz v0, :cond_2

    .line 28
    .line 29
    iget-object v0, p0, Lnwo;->d:Landroid/content/Context;

    .line 30
    .line 31
    new-instance v5, Lnwt;

    .line 32
    .line 33
    invoke-direct {v5, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;-><init>(Landroid/content/Context;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v5, v4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->K(I)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->M()V

    .line 40
    .line 41
    .line 42
    iget-object v0, p0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 43
    .line 44
    invoke-virtual {v0, v5}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    instance-of v6, v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 52
    .line 53
    if-eqz v6, :cond_4

    .line 54
    .line 55
    check-cast v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 56
    .line 57
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingLeft()I

    .line 58
    .line 59
    .line 60
    move-result v6

    .line 61
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingTop()I

    .line 62
    .line 63
    .line 64
    move-result v7

    .line 65
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingRight()I

    .line 66
    .line 67
    .line 68
    move-result v8

    .line 69
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingBottom()I

    .line 70
    .line 71
    .line 72
    move-result v9

    .line 73
    if-nez v6, :cond_1

    .line 74
    .line 75
    if-eqz v8, :cond_4

    .line 76
    .line 77
    move v6, v4

    .line 78
    :cond_1
    new-instance v10, Landroid/graphics/Rect;

    .line 79
    .line 80
    invoke-direct {v10, v6, v7, v8, v9}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 81
    .line 82
    .line 83
    iput-object v10, p0, Lnwo;->L:Landroid/graphics/Rect;

    .line 84
    .line 85
    invoke-virtual {v0, v4, v4, v4, v4}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setPadding(IIII)V

    .line 86
    .line 87
    .line 88
    iget v7, v5, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 89
    .line 90
    iget v9, v5, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 91
    .line 92
    new-instance v10, Landroid/graphics/Rect;

    .line 93
    .line 94
    invoke-direct {v10, v7, v4, v9, v4}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 95
    .line 96
    .line 97
    iput-object v10, p0, Lnwo;->M:Landroid/graphics/Rect;

    .line 98
    .line 99
    add-int/2addr v7, v6

    .line 100
    iput v7, v5, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 101
    .line 102
    add-int/2addr v9, v8

    .line 103
    iput v9, v5, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 104
    .line 105
    invoke-virtual {v0, v5}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_2
    iget-object v0, p0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 110
    .line 111
    iget-object v5, p0, Lnwo;->n:Lnvo;

    .line 112
    .line 113
    iget v5, v5, Lnvo;->d:I

    .line 114
    .line 115
    add-int/2addr v5, v2

    .line 116
    new-instance v6, Landroid/support/v7/widget/GridLayoutManager;

    .line 117
    .line 118
    invoke-direct {v6, v5, v3}, Landroid/support/v7/widget/GridLayoutManager;-><init>(I[B)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0, v6}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    instance-of v6, v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 129
    .line 130
    if-eqz v6, :cond_4

    .line 131
    .line 132
    check-cast v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 133
    .line 134
    iget-object v6, p0, Lnwo;->L:Landroid/graphics/Rect;

    .line 135
    .line 136
    if-eqz v6, :cond_3

    .line 137
    .line 138
    iget v6, v6, Landroid/graphics/Rect;->left:I

    .line 139
    .line 140
    iget-object v7, p0, Lnwo;->L:Landroid/graphics/Rect;

    .line 141
    .line 142
    iget v7, v7, Landroid/graphics/Rect;->top:I

    .line 143
    .line 144
    iget-object v8, p0, Lnwo;->L:Landroid/graphics/Rect;

    .line 145
    .line 146
    iget v8, v8, Landroid/graphics/Rect;->right:I

    .line 147
    .line 148
    iget-object v9, p0, Lnwo;->L:Landroid/graphics/Rect;

    .line 149
    .line 150
    iget v9, v9, Landroid/graphics/Rect;->bottom:I

    .line 151
    .line 152
    invoke-virtual {v0, v6, v7, v8, v9}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setPadding(IIII)V

    .line 153
    .line 154
    .line 155
    iput-object v3, p0, Lnwo;->L:Landroid/graphics/Rect;

    .line 156
    .line 157
    :cond_3
    iget-object v6, p0, Lnwo;->M:Landroid/graphics/Rect;

    .line 158
    .line 159
    if-eqz v6, :cond_4

    .line 160
    .line 161
    iget v6, v6, Landroid/graphics/Rect;->left:I

    .line 162
    .line 163
    iput v6, v5, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 164
    .line 165
    iget-object v6, p0, Lnwo;->M:Landroid/graphics/Rect;

    .line 166
    .line 167
    iget v6, v6, Landroid/graphics/Rect;->right:I

    .line 168
    .line 169
    iput v6, v5, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 170
    .line 171
    iput-object v3, p0, Lnwo;->M:Landroid/graphics/Rect;

    .line 172
    .line 173
    invoke-virtual {v0, v5}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 174
    .line 175
    .line 176
    :cond_4
    :goto_0
    iget-boolean v0, p0, Lnwo;->E:Z

    .line 177
    .line 178
    if-eq p2, v0, :cond_5

    .line 179
    .line 180
    iget-boolean v0, p0, Lnwo;->F:Z

    .line 181
    .line 182
    if-eqz v0, :cond_5

    .line 183
    .line 184
    move v0, v2

    .line 185
    goto :goto_1

    .line 186
    :cond_5
    move v0, v4

    .line 187
    :goto_1
    iget-object v5, p0, Lnwo;->J:Lnwk;

    .line 188
    .line 189
    if-ne v1, v5, :cond_6

    .line 190
    .line 191
    if-eqz v0, :cond_9

    .line 192
    .line 193
    :cond_6
    iget-object v0, p0, Lnwo;->r:Lnwi;

    .line 194
    .line 195
    iget-object v1, v0, Lnwi;->b:Landroid/content/Context;

    .line 196
    .line 197
    iget-boolean v6, v0, Lnwi;->c:Z

    .line 198
    .line 199
    if-eqz v6, :cond_7

    .line 200
    .line 201
    if-eqz p2, :cond_7

    .line 202
    .line 203
    move v6, v2

    .line 204
    goto :goto_2

    .line 205
    :cond_7
    move v6, v4

    .line 206
    :goto_2
    invoke-virtual {v0, v1, v5, v6}, Lnwi;->a(Landroid/content/Context;Lnwk;Z)Lreh;

    .line 207
    .line 208
    .line 209
    move-result-object v1

    .line 210
    iput-object v1, v0, Lnwi;->g:Lreh;

    .line 211
    .line 212
    sget-object v1, Lnwk;->b:Lnwk;

    .line 213
    .line 214
    if-eq v5, v1, :cond_8

    .line 215
    .line 216
    move v2, v4

    .line 217
    :cond_8
    iput-boolean v2, v0, Lnwi;->h:Z

    .line 218
    .line 219
    iget-object v1, v0, Lnwi;->r:Lnyp;

    .line 220
    .line 221
    iget-object v2, v0, Lnwi;->i:Lnxd;

    .line 222
    .line 223
    invoke-virtual {v1, v2}, Lnyp;->c(Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    new-instance v2, Lnxd;

    .line 227
    .line 228
    iget-object v4, v0, Lnwi;->g:Lreh;

    .line 229
    .line 230
    invoke-direct {v2, v4}, Lnes;-><init>(Lreh;)V

    .line 231
    .line 232
    .line 233
    iput-object v2, v0, Lnwi;->i:Lnxd;

    .line 234
    .line 235
    iget-object v2, v0, Lnwi;->i:Lnxd;

    .line 236
    .line 237
    invoke-virtual {v1, v2, v2}, Lnyp;->e(Ljava/lang/Object;Lnes;)V

    .line 238
    .line 239
    .line 240
    iget-object v0, v0, Lnwi;->g:Lreh;

    .line 241
    .line 242
    iput-object v0, p0, Lnwo;->o:Lreh;

    .line 243
    .line 244
    :cond_9
    iget-object v0, p0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 245
    .line 246
    iget-object v1, p0, Lnwo;->o:Lreh;

    .line 247
    .line 248
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 249
    .line 250
    .line 251
    iput-boolean p2, p0, Lnwo;->E:Z

    .line 252
    .line 253
    instance-of p2, p1, Ljava/util/Map;

    .line 254
    .line 255
    if-eqz p2, :cond_a

    .line 256
    .line 257
    move-object v1, p1

    .line 258
    check-cast v1, Ljava/util/Map;

    .line 259
    .line 260
    const-string v2, "initial_data"

    .line 261
    .line 262
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    instance-of v2, v1, Lnvn;

    .line 267
    .line 268
    if-eqz v2, :cond_a

    .line 269
    .line 270
    check-cast v1, Lnvn;

    .line 271
    .line 272
    goto :goto_3

    .line 273
    :cond_a
    move-object v1, v3

    .line 274
    :goto_3
    if-eqz v1, :cond_e

    .line 275
    .line 276
    iget-object v2, p0, Lnwo;->r:Lnwi;

    .line 277
    .line 278
    if-eqz v2, :cond_e

    .line 279
    .line 280
    invoke-virtual {v2}, Lnwi;->b()V

    .line 281
    .line 282
    .line 283
    iget-object p1, v2, Lnwi;->g:Lreh;

    .line 284
    .line 285
    const-class p2, Lnxc;

    .line 286
    .line 287
    iget-object v2, v1, Lnvn;->a:Lwyx;

    .line 288
    .line 289
    invoke-virtual {p1, p2, v2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 290
    .line 291
    .line 292
    iget-object p1, v1, Lnvn;->b:Lwrk;

    .line 293
    .line 294
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 295
    .line 296
    .line 297
    move-result p2

    .line 298
    if-eqz p2, :cond_b

    .line 299
    .line 300
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object p1

    .line 304
    check-cast p1, Lnsu;

    .line 305
    .line 306
    iput-object p1, p0, Lnwo;->p:Lnsu;

    .line 307
    .line 308
    :cond_b
    if-eqz v0, :cond_c

    .line 309
    .line 310
    iget-object p1, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 311
    .line 312
    instance-of p2, p1, Landroid/support/v7/widget/LinearLayoutManager;

    .line 313
    .line 314
    if-eqz p2, :cond_c

    .line 315
    .line 316
    check-cast p1, Landroid/support/v7/widget/LinearLayoutManager;

    .line 317
    .line 318
    iget p2, v1, Lnvn;->d:I

    .line 319
    .line 320
    iget v0, v1, Lnvn;->e:I

    .line 321
    .line 322
    invoke-virtual {p1, p2, v0}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 323
    .line 324
    .line 325
    :cond_c
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 326
    .line 327
    .line 328
    move-result p1

    .line 329
    if-eqz p1, :cond_d

    .line 330
    .line 331
    sget-object p1, Lxuf;->d:Lxuf;

    .line 332
    .line 333
    invoke-virtual {p0, p1}, Lnwo;->a(Lxuf;)V

    .line 334
    .line 335
    .line 336
    goto/16 :goto_5

    .line 337
    .line 338
    :cond_d
    sget-object p1, Lxuf;->f:Lxuf;

    .line 339
    .line 340
    invoke-virtual {p0, p1}, Lnwo;->a(Lxuf;)V

    .line 341
    .line 342
    .line 343
    goto/16 :goto_5

    .line 344
    .line 345
    :cond_e
    if-eqz p2, :cond_f

    .line 346
    .line 347
    check-cast p1, Ljava/util/Map;

    .line 348
    .line 349
    const-string p2, "query"

    .line 350
    .line 351
    invoke-interface {p1, p2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object p1

    .line 355
    instance-of p2, p1, Ljava/lang/String;

    .line 356
    .line 357
    if-eqz p2, :cond_f

    .line 358
    .line 359
    check-cast p1, Ljava/lang/String;

    .line 360
    .line 361
    iput-object p1, p0, Lnwo;->q:Ljava/lang/String;

    .line 362
    .line 363
    :cond_f
    iget-object p1, p0, Lnwo;->q:Ljava/lang/String;

    .line 364
    .line 365
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 366
    .line 367
    .line 368
    move-result p1

    .line 369
    if-eqz p1, :cond_10

    .line 370
    .line 371
    sget-object p1, Lxuf;->b:Lxuf;

    .line 372
    .line 373
    invoke-virtual {p0, p1}, Lnwo;->a(Lxuf;)V

    .line 374
    .line 375
    .line 376
    goto :goto_5

    .line 377
    :cond_10
    sget-object p1, Lxuf;->c:Lxuf;

    .line 378
    .line 379
    invoke-virtual {p0, p1}, Lnwo;->a(Lxuf;)V

    .line 380
    .line 381
    .line 382
    iget-object p1, p0, Lnwo;->q:Ljava/lang/String;

    .line 383
    .line 384
    iget-object p2, p0, Lnwo;->K:Lnvy;

    .line 385
    .line 386
    check-cast p2, Ljba;

    .line 387
    .line 388
    iget-object p2, p2, Ljba;->q:Lnvt;

    .line 389
    .line 390
    if-nez p2, :cond_11

    .line 391
    .line 392
    new-instance p2, Ljava/lang/IllegalStateException;

    .line 393
    .line 394
    const-string v0, "EmojiKitchenSearchEngine is null"

    .line 395
    .line 396
    invoke-direct {p2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 397
    .line 398
    .line 399
    invoke-static {p2}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 400
    .line 401
    .line 402
    move-result-object p2

    .line 403
    goto :goto_4

    .line 404
    :cond_11
    new-instance v0, Lnvp;

    .line 405
    .line 406
    sget-object v1, Ljas;->l:Lomh;

    .line 407
    .line 408
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v1

    .line 412
    check-cast v1, Ljava/lang/Long;

    .line 413
    .line 414
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 415
    .line 416
    .line 417
    move-result v1

    .line 418
    sget-object v2, Ljas;->f:Lomh;

    .line 419
    .line 420
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 421
    .line 422
    .line 423
    move-result-object v2

    .line 424
    check-cast v2, Ljava/lang/Long;

    .line 425
    .line 426
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 427
    .line 428
    .line 429
    move-result v2

    .line 430
    sget-object v4, Ljas;->x:Lomh;

    .line 431
    .line 432
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object v4

    .line 436
    check-cast v4, Ljava/lang/Double;

    .line 437
    .line 438
    invoke-virtual {v4}, Ljava/lang/Double;->floatValue()F

    .line 439
    .line 440
    .line 441
    move-result v4

    .line 442
    sget-object v5, Lnvs;->a:Lnvs;

    .line 443
    .line 444
    invoke-direct {v0, v1, v2, v4, v5}, Lnvp;-><init>(IIFLnvs;)V

    .line 445
    .line 446
    .line 447
    invoke-interface {p2, p1, v0}, Lnvt;->b(Ljava/lang/String;Lnvp;)Lorm;

    .line 448
    .line 449
    .line 450
    move-result-object p2

    .line 451
    :goto_4
    new-instance v0, Lorv;

    .line 452
    .line 453
    invoke-direct {v0}, Lorv;-><init>()V

    .line 454
    .line 455
    .line 456
    new-instance v1, Lnwe;

    .line 457
    .line 458
    const/4 v2, 0x7

    .line 459
    invoke-direct {v1, p0, p1, v2, v3}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 460
    .line 461
    .line 462
    invoke-virtual {v0, v1}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 463
    .line 464
    .line 465
    new-instance p1, Lmap;

    .line 466
    .line 467
    const/16 v1, 0xd

    .line 468
    .line 469
    invoke-direct {p1, p0, v1}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 470
    .line 471
    .line 472
    invoke-virtual {v0, p1}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 473
    .line 474
    .line 475
    sget-object p1, Lnqi;->b:Lnqi;

    .line 476
    .line 477
    iput-object p1, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 478
    .line 479
    iget-object p1, p0, Lnwo;->x:Lcdh;

    .line 480
    .line 481
    iput-object p1, v0, Lorv;->b:Lcdh;

    .line 482
    .line 483
    sget-object p1, Lcdb;->c:Lcdb;

    .line 484
    .line 485
    iput-object p1, v0, Lorv;->c:Lcdb;

    .line 486
    .line 487
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 488
    .line 489
    .line 490
    move-result-object p1

    .line 491
    invoke-virtual {p2, p1}, Lorm;->E(Lorh;)V

    .line 492
    .line 493
    .line 494
    :goto_5
    iget-object p1, p0, Lnwo;->i:Landroid/view/ViewGroup;

    .line 495
    .line 496
    new-instance p2, Landroid/animation/LayoutTransition;

    .line 497
    .line 498
    invoke-direct {p2}, Landroid/animation/LayoutTransition;-><init>()V

    .line 499
    .line 500
    .line 501
    invoke-virtual {p1, p2}, Landroid/view/ViewGroup;->setLayoutTransition(Landroid/animation/LayoutTransition;)V

    .line 502
    .line 503
    .line 504
    iget-object p0, p0, Lnwo;->t:Lqpl;

    .line 505
    .line 506
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 507
    .line 508
    .line 509
    move-result-object p1

    .line 510
    const-class p2, Lreo;

    .line 511
    .line 512
    sget-object v0, Lnqi;->b:Lnqi;

    .line 513
    .line 514
    invoke-virtual {p1, p0, p2, v0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 515
    .line 516
    .line 517
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    iget-object v0, p0, Lnwo;->h:Landroid/widget/TextView;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lnwo;->g:Landroid/view/View;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x1

    .line 21
    invoke-direct {p0, v0}, Lnwo;->k(I)V

    .line 22
    .line 23
    .line 24
    invoke-direct {p0}, Lnwo;->i()V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    iget-object v0, p0, Lnwo;->C:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lnwo;->D:Landroid/widget/TextView;

    .line 8
    .line 9
    const/16 v0, 0x8

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setVisibility(I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
