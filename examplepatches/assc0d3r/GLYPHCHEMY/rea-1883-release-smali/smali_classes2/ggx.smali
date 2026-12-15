.class public final synthetic Lggx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnScrollChangeListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;I)V
    .locals 0

    .line 1
    iput p2, p0, Lggx;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lggx;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 9
    iput p2, p0, Lggx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lggx;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onScrollChange(Landroid/view/View;IIII)V
    .locals 6

    .line 1
    iget p3, p0, Lggx;->$cid:I

    .line 2
    .line 3
    const/4 p5, 0x1

    .line 4
    if-eqz p3, :cond_2

    .line 5
    .line 6
    if-eq p3, p5, :cond_1

    .line 7
    .line 8
    const-string p3, "v"

    .line 9
    .line 10
    invoke-static {p1, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lggx;->a:Ljava/lang/Object;

    .line 14
    .line 15
    move-object v0, p0

    .line 16
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 17
    .line 18
    iget-object p0, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->f:Landroid/widget/LinearLayout;

    .line 19
    .line 20
    if-eqz p0, :cond_3

    .line 21
    .line 22
    iget-object p3, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->g:Landroid/widget/HorizontalScrollView;

    .line 23
    .line 24
    if-eqz p3, :cond_3

    .line 25
    .line 26
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->h:Landroid/widget/ImageView;

    .line 27
    .line 28
    if-eqz v1, :cond_3

    .line 29
    .line 30
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->i:Landroid/widget/ImageView;

    .line 31
    .line 32
    if-eqz v2, :cond_3

    .line 33
    .line 34
    invoke-virtual {p3}, Landroid/widget/HorizontalScrollView;->getWidth()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    invoke-virtual {p0}, Landroid/widget/LinearLayout;->getWidth()I

    .line 39
    .line 40
    .line 41
    move-result v5

    .line 42
    move v3, p2

    .line 43
    invoke-virtual/range {v0 .. v5}, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->m(Landroid/view/View;Landroid/view/View;III)V

    .line 44
    .line 45
    .line 46
    iget-boolean p0, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->j:Z

    .line 47
    .line 48
    if-nez p0, :cond_0

    .line 49
    .line 50
    if-eq v3, p4, :cond_0

    .line 51
    .line 52
    iput-boolean p5, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->j:Z

    .line 53
    .line 54
    :cond_0
    iget-object p0, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->k:Ljava/lang/Runnable;

    .line 55
    .line 56
    invoke-virtual {p1, p0}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 57
    .line 58
    .line 59
    const-wide/16 p2, 0x32

    .line 60
    .line 61
    invoke-virtual {p1, p0, p2, p3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_1
    iget-object p0, p0, Lggx;->a:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Lfnm;

    .line 68
    .line 69
    iget-boolean p0, p0, Lfnm;->t:Z

    .line 70
    .line 71
    if-eqz p0, :cond_3

    .line 72
    .line 73
    const-string p0, "agentic_dictation_edits_tooltip"

    .line 74
    .line 75
    invoke-static {p0, p5, p5}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_2
    iget-object p0, p0, Lggx;->a:Ljava/lang/Object;

    .line 80
    .line 81
    sget-object p1, Lgha;->a:Lomh;

    .line 82
    .line 83
    check-cast p0, Ljava/lang/String;

    .line 84
    .line 85
    const/4 p1, 0x0

    .line 86
    invoke-static {p0, p1, p5}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 87
    .line 88
    .line 89
    :cond_3
    :goto_0
    return-void
.end method
