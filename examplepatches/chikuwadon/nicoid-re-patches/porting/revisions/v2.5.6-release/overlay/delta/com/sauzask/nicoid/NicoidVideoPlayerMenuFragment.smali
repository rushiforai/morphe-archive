.class public Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;
.super Landroidx/fragment/app/Fragment;
.source ""


# instance fields
.field public Y:Landroid/view/View;

.field public Z:Landroid/app/Activity;

.field public a0:Le/e/a/l3/g;


# virtual methods
.method public a(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;
    .registers 8

    const-string p2, ""

    const/4 p3, 0x0

    const v0, 0x7f0b0077

    invoke-virtual {p1, v0, p3}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Y:Landroid/view/View;

    invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->k()Landroidx/fragment/app/FragmentActivity;

    move-result-object v0

    iput-object v0, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    :try_start_0
    new-instance v0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$a;

    invoke-direct {v0, p0, p1}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$a;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;Landroid/view/LayoutInflater;)V

    iget-object p1, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Y:Landroid/view/View;

    const v1, 0x7f08006a

    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/EditText;

    iget-object v1, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v2, 0x7f0f0038

    invoke-virtual {v1, v2}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {p1, v1}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    invoke-virtual {p1, p2}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    const/4 v1, 0x0

    invoke-virtual {p1, v1}, Landroid/widget/EditText;->setFocusable(Z)V

    invoke-virtual {p1, v0}, Landroid/widget/EditText;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    iget-object v0, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Y:Landroid/view/View;

    const v2, 0x7f080069

    invoke-virtual {v0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/EditText;

    iget-object v2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v3, 0x7f0f0037

    invoke-virtual {v2, v3}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    invoke-virtual {v0, p2}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    invoke-virtual {v0, v1}, Landroid/widget/EditText;->setFocusable(Z)V

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    invoke-static {p2}, Le/e/a/v0;->b(Landroid/content/Context;)Landroid/view/View$OnTouchListener;

    move-result-object p2

    invoke-virtual {v0, p2}, Landroid/widget/EditText;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v2, 0x7f0f00cb

    invoke-virtual {p2, v2}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    const/16 v2, 0x11

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    invoke-virtual {p0, p2, v3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance v3, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$d;

    invoke-direct {v3, p0, p1, v0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$d;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;Landroid/widget/EditText;Landroid/widget/EditText;)V

    invoke-virtual {p2, v3}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    iget-object p1, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Y:Landroid/view/View;

    const v0, 0x7f08006d

    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/LinearLayout;

    const/4 v0, 0x1

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->setOrientation(I)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {p1, v2}, Landroid/widget/LinearLayout;->setGravity(I)V

    invoke-virtual {p1, v1}, Landroid/widget/LinearLayout;->setVisibility(I)V

    iget-object p1, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Y:Landroid/view/View;

    const p2, 0x7f0801d7

    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/LinearLayout;

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a0:Le/e/a/l3/g;

    invoke-interface {p2}, Le/e/a/l3/g;->t()[Ljava/lang/Boolean;

    move-result-object p2

    aget-object v2, p2, v1

    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v2

    if-eqz v2, :cond_0

    iget-object v2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v3, 0x7f0f00c9

    invoke-virtual {v2, v3}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object v2

    goto :goto_0

    :cond_0
    iget-object v2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v3, 0x7f0f00c8

    invoke-virtual {v2, v3}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object v2

    :goto_0
    invoke-virtual {p0, v2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object v2

    aget-object p2, p2, v0

    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p2

    if-eqz p2, :cond_1

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v0, 0x7f0f0025

    invoke-virtual {p2, v0}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {v2, p2}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V

    invoke-virtual {v2, v1}, Landroid/widget/Button;->setEnabled(Z)V

    :cond_1
    new-instance p2, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$e;

    invoke-direct {p2, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$e;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {v2, p2}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-static {}, Le/e/a/v0;->f()I

    move-result p2

    const/16 v0, 0x12

    if-le p2, v0, :cond_2

    const-string p2, "\u518d\u751f\u901f\u5ea6\u5909\u66f4"

    invoke-virtual {p0, p2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance v0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$f;

    invoke-direct {v0, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$f;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {p2, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    :cond_2
    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v0, 0x7f0f00d0

    invoke-virtual {p2, v0}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p0, p2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance v0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$g;

    invoke-direct {v0, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$g;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {p2, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v0, 0x7f0f00d1

    invoke-virtual {p2, v0}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p0, p2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance v0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$h;

    invoke-direct {v0, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$h;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {p2, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v0, 0x7f0f00ce

    invoke-virtual {p2, v0}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p0, p2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance v0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$i;

    invoke-direct {v0, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$i;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {p2, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v0, 0x7f0f00d3

    invoke-virtual {p2, v0}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p0, p2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance v0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$j;

    invoke-direct {v0, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$j;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {p2, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-static {p0, p1}, Le/e/a/LocalPlaylists;->addPlayerButton256(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;Landroid/widget/LinearLayout;)V

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v0, 0x7f0f00d2

    invoke-virtual {p2, v0}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p0, p2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance v0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$k;

    invoke-direct {v0, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$k;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {p2, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v0, 0x7f0f00cd

    invoke-virtual {p2, v0}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p0, p2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance v0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$b;

    invoke-direct {v0, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$b;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {p2, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    iget-object p2, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    const v0, 0x7f0f00cf

    invoke-virtual {p2, v0}, Landroid/app/Activity;->getString(I)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p0, p2, p3}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object p2

    new-instance p3, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$c;

    invoke-direct {p3, p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$c;-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V

    invoke-virtual {p2, p3}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    :catch_0
    move-exception p1

    invoke-virtual {p1}, Ljava/lang/Exception;->printStackTrace()V

    :goto_1
    iget-object p1, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Y:Landroid/view/View;

    return-object p1
.end method

.method public final a(Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;
    .registers 4

    iget-object v0, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Y:Landroid/view/View;

    invoke-static {v0}, Le/e/a/AmbientCard217;->registerMenu(Landroid/view/View;)V

    iget-object v0, p0, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;->Z:Landroid/app/Activity;

    invoke-static {v0, p1, p2}, Le/e/a/PlayerDownloads116;->menuButton(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Integer;)Landroid/widget/Button;

    move-result-object v0

    return-object v0
.end method
