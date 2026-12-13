.class final Le/e/a/SettingsValueStyle246$Row;
.super Ljava/lang/Object;
.source "SettingsValueStyle246.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/SettingsValueStyle246;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x1a
    name = "Row"
.end annotation


# instance fields
.field final description:Ljava/lang/String;

.field private descriptionColor:I

.field final label:Ljava/lang/String;

.field final modified:Z

.field private summary:Landroid/text/SpannableString;

.field private valueColor:I


# direct methods
.method constructor <init>(Ljava/lang/String;Ljava/lang/String;Z)V
    .registers 4

    .line 251
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 252
    iput-object p1, p0, Le/e/a/SettingsValueStyle246$Row;->label:Ljava/lang/String;

    .line 253
    iput-object p2, p0, Le/e/a/SettingsValueStyle246$Row;->description:Ljava/lang/String;

    .line 254
    iput-boolean p3, p0, Le/e/a/SettingsValueStyle246$Row;->modified:Z

    .line 255
    return-void
.end method


# virtual methods
.method bind(Landroid/widget/TextView;)V
    .registers 9

    .line 258
    invoke-virtual {p1}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    move-result-object v0

    .line 259
    invoke-virtual {p1}, Landroid/widget/TextView;->getCurrentTextColor()I

    move-result v1

    .line 260
    const v2, 0x1010036

    # invokes: Le/e/a/SettingsValueStyle246;->color(Landroid/content/Context;ILandroid/view/View;I)I
    invoke-static {v0, v2, p1, v1}, Le/e/a/SettingsValueStyle246;->access$0(Landroid/content/Context;ILandroid/view/View;I)I

    move-result v2

    .line 261
    iget-boolean v3, p0, Le/e/a/SettingsValueStyle246$Row;->modified:Z

    if-eqz v3, :cond_1a

    const v3, 0x7f03005e

    # invokes: Le/e/a/SettingsValueStyle246;->color(Landroid/content/Context;ILandroid/view/View;I)I
    invoke-static {v0, v3, p1, v2}, Le/e/a/SettingsValueStyle246;->access$0(Landroid/content/Context;ILandroid/view/View;I)I

    move-result v2

    .line 262
    :cond_1a
    iget-object v0, p0, Le/e/a/SettingsValueStyle246$Row;->summary:Landroid/text/SpannableString;

    const/4 v3, 0x0

    if-eqz v0, :cond_29

    iget v0, p0, Le/e/a/SettingsValueStyle246$Row;->valueColor:I

    if-ne v2, v0, :cond_29

    iget v0, p0, Le/e/a/SettingsValueStyle246$Row;->descriptionColor:I

    if-ne v1, v0, :cond_29

    goto/16 :goto_a9

    .line 263
    :cond_29
    iput v2, p0, Le/e/a/SettingsValueStyle246$Row;->valueColor:I

    .line 264
    iput v1, p0, Le/e/a/SettingsValueStyle246$Row;->descriptionColor:I

    .line 265
    new-instance v0, Landroid/text/SpannableString;

    iget-object v4, p0, Le/e/a/SettingsValueStyle246$Row;->description:Ljava/lang/String;

    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_3a

    iget-object v4, p0, Le/e/a/SettingsValueStyle246$Row;->label:Ljava/lang/String;

    goto :goto_55

    :cond_3a
    new-instance v4, Ljava/lang/StringBuilder;

    iget-object v5, p0, Le/e/a/SettingsValueStyle246$Row;->label:Ljava/lang/String;

    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v5

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v5, " \u2502 "

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-object v5, p0, Le/e/a/SettingsValueStyle246$Row;->description:Ljava/lang/String;

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    :goto_55
    invoke-direct {v0, v4}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    iput-object v0, p0, Le/e/a/SettingsValueStyle246$Row;->summary:Landroid/text/SpannableString;

    .line 266
    iget-object v0, p0, Le/e/a/SettingsValueStyle246$Row;->summary:Landroid/text/SpannableString;

    new-instance v4, Le/e/a/SettingsValueStyle246$TextStyle;

    const/16 v5, 0x1f4

    invoke-direct {v4, v2, v5}, Le/e/a/SettingsValueStyle246$TextStyle;-><init>(II)V

    iget-object v2, p0, Le/e/a/SettingsValueStyle246$Row;->label:Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v2

    # invokes: Le/e/a/SettingsValueStyle246;->span(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V
    invoke-static {v0, v4, v3, v2}, Le/e/a/SettingsValueStyle246;->access$1(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V

    .line 267
    iget-object v0, p0, Le/e/a/SettingsValueStyle246$Row;->description:Ljava/lang/String;

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_a9

    .line 268
    iget-object v0, p0, Le/e/a/SettingsValueStyle246$Row;->label:Ljava/lang/String;

    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, 0x1

    .line 269
    ushr-int/lit8 v2, v1, 0x18

    mul-int/lit8 v2, v2, 0x3

    div-int/lit8 v2, v2, 0x5

    .line 270
    const v4, 0xffffff

    and-int/2addr v4, v1

    shl-int/lit8 v2, v2, 0x18

    or-int/2addr v4, v2

    .line 271
    iget-object v2, p0, Le/e/a/SettingsValueStyle246$Row;->summary:Landroid/text/SpannableString;

    new-instance v5, Le/e/a/SettingsValueStyle246$TextStyle;

    const/16 v6, 0x190

    invoke-direct {v5, v4, v6}, Le/e/a/SettingsValueStyle246$TextStyle;-><init>(II)V

    add-int/lit8 v4, v0, 0x1

    # invokes: Le/e/a/SettingsValueStyle246;->span(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V
    invoke-static {v2, v5, v0, v4}, Le/e/a/SettingsValueStyle246;->access$1(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V

    .line 272
    iget-object v2, p0, Le/e/a/SettingsValueStyle246$Row;->summary:Landroid/text/SpannableString;

    new-instance v4, Le/e/a/SettingsValueStyle246$TextStyle;

    invoke-direct {v4, v1, v6}, Le/e/a/SettingsValueStyle246$TextStyle;-><init>(II)V

    add-int/lit8 v0, v0, 0x2

    iget-object v1, p0, Le/e/a/SettingsValueStyle246$Row;->summary:Landroid/text/SpannableString;

    invoke-virtual {v1}, Landroid/text/SpannableString;->length()I

    move-result v1

    # invokes: Le/e/a/SettingsValueStyle246;->span(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V
    invoke-static {v2, v4, v0, v1}, Le/e/a/SettingsValueStyle246;->access$1(Landroid/text/SpannableString;Le/e/a/SettingsValueStyle246$TextStyle;II)V

    .line 275
    :cond_a9
    :goto_a9
    iget-object v0, p0, Le/e/a/SettingsValueStyle246$Row;->summary:Landroid/text/SpannableString;

    invoke-virtual {p1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/text/SpannableString;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_ba

    iget-object v0, p0, Le/e/a/SettingsValueStyle246$Row;->summary:Landroid/text/SpannableString;

    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 276
    :cond_ba
    invoke-virtual {p1}, Landroid/widget/TextView;->getVisibility()I

    move-result v0

    if-eqz v0, :cond_c3

    invoke-virtual {p1, v3}, Landroid/widget/TextView;->setVisibility(I)V

    .line 277
    :cond_c3
    return-void
.end method
