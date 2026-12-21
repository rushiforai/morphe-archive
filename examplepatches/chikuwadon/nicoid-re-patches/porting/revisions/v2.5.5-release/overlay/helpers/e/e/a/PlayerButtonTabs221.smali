.class final Le/e/a/PlayerButtonTabs221;
.super Landroid/widget/LinearLayout;


# instance fields
.field final dialog:Landroid/app/Dialog;

.field line0:Landroid/view/View;

.field line1:Landroid/view/View;

.field final normal:Le/e/a/PlayerButtonPage221;

.field final popup:Le/e/a/PlayerButtonPage221;

.field final prefs:Landroid/content/SharedPreferences;

.field selected:Z

.field tab0:Landroid/widget/TextView;

.field tab1:Landroid/widget/TextView;


# direct methods
.method constructor <init>(Landroid/content/Context;Landroid/content/SharedPreferences;Landroid/app/Dialog;)V
    .registers 14

    invoke-direct {p0, p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    iput-object p2, p0, Le/e/a/PlayerButtonTabs221;->prefs:Landroid/content/SharedPreferences;

    iput-object p3, p0, Le/e/a/PlayerButtonTabs221;->dialog:Landroid/app/Dialog;

    const/4 v0, 0x1

    invoke-virtual {p0, v0}, Landroid/widget/LinearLayout;->setOrientation(I)V

    new-instance v1, Landroid/widget/LinearLayout;

    invoke-direct {v1, p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x0

    invoke-direct {p0, v1, v2}, Le/e/a/PlayerButtonTabs221;->addTab(Landroid/widget/LinearLayout;Z)V

    invoke-direct {p0, v1, v0}, Le/e/a/PlayerButtonTabs221;->addTab(Landroid/widget/LinearLayout;Z)V

    invoke-virtual {p0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v3, Le/e/a/PlayerButtonPage221;

    invoke-direct {v3, p1, p2, v2}, Le/e/a/PlayerButtonPage221;-><init>(Landroid/content/Context;Landroid/content/SharedPreferences;Z)V

    iput-object v3, p0, Le/e/a/PlayerButtonTabs221;->normal:Le/e/a/PlayerButtonPage221;

    new-instance v4, Le/e/a/PlayerButtonPage221;

    invoke-direct {v4, p1, p2, v0}, Le/e/a/PlayerButtonPage221;-><init>(Landroid/content/Context;Landroid/content/SharedPreferences;Z)V

    iput-object v4, p0, Le/e/a/PlayerButtonTabs221;->popup:Le/e/a/PlayerButtonPage221;

    const/4 v5, -0x1

    const/high16 v6, 0x3f800000    # 1.0f

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v7, v5, v2, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {p0, v3, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v7, v5, v2, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {p0, v4, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v1, Landroid/widget/LinearLayout;

    invoke-direct {v1, p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v3, 0x10

    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->setGravity(I)V

    invoke-static {p1, v3}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v3

    invoke-virtual {v1, v3, v2, v3, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const-string/jumbo v3, "\u521d\u671f\u72b6\u614b\u306b\u623b\u3059"

    const/4 v4, 0x2

    invoke-direct {p0, v1, v3, v4}, Le/e/a/PlayerButtonTabs221;->addAction(Landroid/widget/LinearLayout;Ljava/lang/String;I)V

    new-instance v3, Landroid/view/View;

    invoke-direct {v3, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v7, v2, v0, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v1, v3, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const-string/jumbo v3, "\u30ad\u30e3\u30f3\u30bb\u30eb"

    const/4 v4, 0x3

    invoke-direct {p0, v1, v3, v4}, Le/e/a/PlayerButtonTabs221;->addAction(Landroid/widget/LinearLayout;Ljava/lang/String;I)V

    const-string v3, "OK"

    const/4 v4, 0x4

    invoke-direct {p0, v1, v3, v4}, Le/e/a/PlayerButtonTabs221;->addAction(Landroid/widget/LinearLayout;Ljava/lang/String;I)V

    invoke-virtual {p0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {p0, v2}, Le/e/a/PlayerButtonTabs221;->select(Z)V

    return-void
.end method

.method private addAction(Landroid/widget/LinearLayout;Ljava/lang/String;I)V
    .registers 9

    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    new-instance v1, Le/e/a/PlayerButtonTabs221$Action;

    invoke-direct {v1, p0, p3}, Le/e/a/PlayerButtonTabs221$Action;-><init>(Le/e/a/PlayerButtonTabs221;I)V

    invoke-static {v0, p2, v1}, Le/e/a/PlayerButtons193;->action(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Runnable;)Landroid/widget/TextView;

    move-result-object v1

    const/16 v2, 0x30

    invoke-static {v0, v2}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v2

    new-instance v3, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v4, -0x2

    invoke-direct {v3, v4, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p1, v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method private addTab(Landroid/widget/LinearLayout;Z)V
    .registers 12

    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/PanelUi;->column(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    invoke-static {v0, p2}, Le/e/a/PlayerButtonModes221;->title(Landroid/content/Context;Z)Ljava/lang/String;

    move-result-object v2

    new-instance v3, Le/e/a/PlayerButtonTabs221$Action;

    invoke-direct {v3, p0, p2}, Le/e/a/PlayerButtonTabs221$Action;-><init>(Le/e/a/PlayerButtonTabs221;I)V

    invoke-static {v0, v2, v3}, Le/e/a/PlayerButtons193;->action(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Runnable;)Landroid/widget/TextView;

    move-result-object v2

    const/4 v3, 0x0

    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setSingleLine(Z)V

    const/4 v4, 0x2

    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setMaxLines(I)V

    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setHorizontallyScrolling(Z)V

    invoke-virtual {v2, v3}, Landroid/view/View;->setMinimumWidth(I)V

    const/high16 v5, 0x41700000    # 15.0f

    invoke-virtual {v2, v5}, Landroid/widget/TextView;->setTextSize(F)V

    const/16 v5, 0x38

    invoke-static {v0, v5}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v5

    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v7, -0x1

    invoke-direct {v6, v7, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v1, v2, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v5, Landroid/view/View;

    invoke-direct {v5, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    invoke-static {v0, v4}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v4

    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v6, v7, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v1, v5, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v7, -0x2

    const/high16 v8, 0x3f800000    # 1.0f

    invoke-direct {v6, v3, v7, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {p1, v1, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    if-eqz p2, :cond_0

    iput-object v2, p0, Le/e/a/PlayerButtonTabs221;->tab1:Landroid/widget/TextView;

    iput-object v5, p0, Le/e/a/PlayerButtonTabs221;->line1:Landroid/view/View;

    return-void

    :cond_0
    iput-object v2, p0, Le/e/a/PlayerButtonTabs221;->tab0:Landroid/widget/TextView;

    iput-object v5, p0, Le/e/a/PlayerButtonTabs221;->line0:Landroid/view/View;

    return-void
.end method

.method static show(Landroid/app/Activity;Z)V
    .registers 10

    invoke-static {p0}, Le/e/a/PlaybackSession;->dialogContext(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiTheme191;->context(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    new-instance v2, Landroid/app/Dialog;

    invoke-direct {v2, v0}, Landroid/app/Dialog;-><init>(Landroid/content/Context;)V

    const/4 v3, 0x1

    invoke-virtual {v2, v3}, Landroid/app/Dialog;->requestWindowFeature(I)Z

    new-instance v3, Le/e/a/PlayerButtonTabs221;

    invoke-direct {v3, v0, v1, v2}, Le/e/a/PlayerButtonTabs221;-><init>(Landroid/content/Context;Landroid/content/SharedPreferences;Landroid/app/Dialog;)V

    invoke-virtual {v3, p1}, Le/e/a/PlayerButtonTabs221;->select(Z)V

    invoke-virtual {v2, v3}, Landroid/app/Dialog;->setContentView(Landroid/view/View;)V

    invoke-static {v3}, Le/e/a/DialogCorner242;->roundedContent(Landroid/view/View;)V

    invoke-virtual {v2}, Landroid/app/Dialog;->show()V

    invoke-static {v2}, Le/e/a/DialogCorner242;->style(Landroid/app/Dialog;)V

    invoke-static {v2}, Le/e/a/AppLocale251;->dialog(Landroid/app/Dialog;)V

    invoke-virtual {v2}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v1

    if-eqz v1, :cond_0

    const/16 v4, 0x1e0

    invoke-static {v0, v4}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v4

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v5

    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v5

    iget v5, v5, Landroid/util/DisplayMetrics;->heightPixels:I

    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    move-result v4

    const/4 v5, -0x1

    invoke-virtual {v1, v5, v4}, Landroid/view/Window;->setLayout(II)V

    :cond_0
    invoke-static {v2}, Le/e/a/Spacing195;->window(Landroid/app/Dialog;)V

    invoke-virtual {v3, p1}, Le/e/a/PlayerButtonTabs221;->select(Z)V

    invoke-static {v2, v3}, Le/e/a/UiDialogs;->glassCustom257(Landroid/app/Dialog;Landroid/view/View;)V

    return-void
.end method

.method private static tabState(Landroid/widget/TextView;Landroid/view/View;Z)V
    .registers 7

    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->accent(Landroid/content/Context;)I

    move-result v1

    const/4 v2, 0x0

    if-eqz p2, :cond_0

    move v3, v1

    goto :goto_0

    :cond_0
    invoke-static {v0}, Le/e/a/PanelUi;->ink(Landroid/content/Context;)I

    move-result v3

    move v1, v2

    :goto_0
    invoke-virtual {p0, v3}, Landroid/widget/TextView;->setTextColor(I)V

    invoke-static {p1, v1}, Le/e/a/FlatUi191;->indicator233(Landroid/view/View;I)V

    invoke-virtual {p0, p2}, Landroid/view/View;->setSelected(Z)V

    const/4 v0, 0x0

    invoke-virtual {p0, v0, p2}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V

    return-void
.end method


# virtual methods
.method handle(I)V
    .registers 5

    const/4 v0, 0x1

    if-gt p1, v0, :cond_1

    if-nez p1, :cond_0

    const/4 v0, 0x0

    :cond_0
    invoke-virtual {p0, v0}, Le/e/a/PlayerButtonTabs221;->select(Z)V

    return-void

    :cond_1
    const/4 v0, 0x2

    if-ne p1, v0, :cond_3

    iget-boolean v0, p0, Le/e/a/PlayerButtonTabs221;->selected:Z

    if-eqz v0, :cond_2

    iget-object v0, p0, Le/e/a/PlayerButtonTabs221;->popup:Le/e/a/PlayerButtonPage221;

    goto :goto_0

    :cond_2
    iget-object v0, p0, Le/e/a/PlayerButtonTabs221;->normal:Le/e/a/PlayerButtonPage221;

    :goto_0
    invoke-virtual {v0}, Le/e/a/PlayerButtonPage221;->reset()V

    return-void

    :cond_3
    const/4 v0, 0x4

    if-ne p1, v0, :cond_4

    iget-object v0, p0, Le/e/a/PlayerButtonTabs221;->prefs:Landroid/content/SharedPreferences;

    iget-object v1, p0, Le/e/a/PlayerButtonTabs221;->normal:Le/e/a/PlayerButtonPage221;

    iget-object v2, p0, Le/e/a/PlayerButtonTabs221;->popup:Le/e/a/PlayerButtonPage221;

    invoke-static {v0, v1, v2}, Le/e/a/PlayerButtonModes221;->saveBoth(Landroid/content/SharedPreferences;Le/e/a/PlayerButtonPage221;Le/e/a/PlayerButtonPage221;)V

    :cond_4
    iget-object v0, p0, Le/e/a/PlayerButtonTabs221;->dialog:Landroid/app/Dialog;

    invoke-virtual {v0}, Landroid/app/Dialog;->dismiss()V

    return-void
.end method

.method select(Z)V
    .registers 6

    iput-boolean p1, p0, Le/e/a/PlayerButtonTabs221;->selected:Z

    iget-object v0, p0, Le/e/a/PlayerButtonTabs221;->normal:Le/e/a/PlayerButtonPage221;

    iget-object v1, p0, Le/e/a/PlayerButtonTabs221;->popup:Le/e/a/PlayerButtonPage221;

    const/4 v2, 0x0

    const/16 v3, 0x8

    if-eqz p1, :cond_0

    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    invoke-virtual {v1, v2}, Landroid/view/View;->setVisibility(I)V

    goto :goto_0

    :cond_0
    invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V

    invoke-virtual {v1, v3}, Landroid/view/View;->setVisibility(I)V

    :goto_0
    iget-object v0, p0, Le/e/a/PlayerButtonTabs221;->tab0:Landroid/widget/TextView;

    iget-object v1, p0, Le/e/a/PlayerButtonTabs221;->line0:Landroid/view/View;

    xor-int/lit8 v2, p1, 0x1

    invoke-static {v0, v1, v2}, Le/e/a/PlayerButtonTabs221;->tabState(Landroid/widget/TextView;Landroid/view/View;Z)V

    iget-object v0, p0, Le/e/a/PlayerButtonTabs221;->tab1:Landroid/widget/TextView;

    iget-object v1, p0, Le/e/a/PlayerButtonTabs221;->line1:Landroid/view/View;

    invoke-static {v0, v1, p1}, Le/e/a/PlayerButtonTabs221;->tabState(Landroid/widget/TextView;Landroid/view/View;Z)V

    return-void
.end method
