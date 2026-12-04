.method private static ripple233(Landroid/content/Context;Landroid/graphics/drawable/Drawable;Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/RippleDrawable;
    .registers 6

    const/4 v0, 0x0

    instance-of v1, p1, Landroid/graphics/drawable/InsetDrawable;

    if-eqz v1, :cond_secondary

    invoke-static {p0}, Le/e/a/UiDialogs;->primaryAccent(Landroid/content/Context;)I

    move-result v1

    invoke-static {v1}, Le/e/a/DialogColors;->onAccent(I)I

    move-result v1

    goto :goto_color

    :cond_secondary
    instance-of v1, p1, Landroid/graphics/drawable/ColorDrawable;

    if-eqz v1, :cond_fallback

    move-object v1, p1

    check-cast v1, Landroid/graphics/drawable/ColorDrawable;

    invoke-virtual {v1}, Landroid/graphics/drawable/ColorDrawable;->getColor()I

    move-result v1

    ushr-int/lit8 v1, v1, 0x18

    if-nez v1, :cond_fallback

    const/4 v1, -0x1

    const/16 v2, 0x16

    invoke-static {p0, v1, v2}, Le/e/a/PanelUi;->round(Landroid/content/Context;II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-static {p0}, Le/e/a/UiDialogs;->actionTextAccent(Landroid/content/Context;)I

    move-result v1

    :goto_color
    const v2, 0xffffff

    and-int/2addr v1, v2

    const/high16 v2, 0x33000000

    or-int/2addr v1, v2

    invoke-static {v1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object p2

    :cond_fallback
    new-instance v1, Landroid/graphics/drawable/RippleDrawable;

    invoke-direct {v1, p2, p1, v0}, Landroid/graphics/drawable/RippleDrawable;-><init>(Landroid/content/res/ColorStateList;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    return-object v1
.end method
