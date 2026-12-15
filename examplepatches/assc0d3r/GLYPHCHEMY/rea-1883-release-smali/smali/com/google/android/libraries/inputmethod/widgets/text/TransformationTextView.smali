.class public Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;
.super Lcom/google/android/material/textview/MaterialTextView;
.source "PG"


# instance fields
.field protected d:Z


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-static {p1}, Ltrt;->a(Landroid/content/Context;)Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-direct {p0, p1}, Lcom/google/android/material/textview/MaterialTextView;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->d:Z

    .line 10
    .line 11
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->a()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 0

    .line 15
    invoke-static {p1}, Ltrt;->a(Landroid/content/Context;)Landroid/content/Context;

    move-result-object p1

    invoke-direct {p0, p1, p2}, Lcom/google/android/material/textview/MaterialTextView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    const/4 p1, 0x0

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->d:Z

    .line 16
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->a()V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 0

    .line 17
    invoke-static {p1}, Ltrt;->a(Landroid/content/Context;)Landroid/content/Context;

    move-result-object p1

    invoke-direct {p0, p1, p2, p3}, Lcom/google/android/material/textview/MaterialTextView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    const/4 p1, 0x0

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->d:Z

    .line 18
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->a()V

    return-void
.end method

.method private final a()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->d:Z

    .line 3
    .line 4
    sget-object v0, Ltrt;->a:Ltrt;

    .line 5
    .line 6
    invoke-virtual {v0, p0}, Ltrt;->c(Landroid/widget/TextView;)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->d:Z

    .line 11
    .line 12
    return-void
.end method
