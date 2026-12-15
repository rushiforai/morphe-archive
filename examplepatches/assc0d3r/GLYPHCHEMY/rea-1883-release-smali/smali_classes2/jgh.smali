.class public final Ljgh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

.field public final c:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public final d:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

.field public e:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiExpandableHeaderController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljgh;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;Lgop;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Ljgh;->e:I

    .line 6
    .line 7
    iput-object p2, p0, Ljgh;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 8
    .line 9
    const v0, 0x7f0b02b0

    .line 10
    .line 11
    .line 12
    invoke-static {p2, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

    .line 17
    .line 18
    iput-object v0, p0, Ljgh;->d:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

    .line 19
    .line 20
    iget v1, p3, Lgop;->c:I

    .line 21
    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    new-instance v2, Landroid/view/ContextThemeWrapper;

    .line 25
    .line 26
    invoke-direct {v2, p1, v1}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 27
    .line 28
    .line 29
    move-object p1, v2

    .line 30
    :cond_0
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    iput-object p1, v0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;->a:Landroid/view/LayoutInflater;

    .line 35
    .line 36
    const p1, 0x7f0b02a9

    .line 37
    .line 38
    .line 39
    invoke-static {p2, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 44
    .line 45
    iput-object p1, p0, Ljgh;->c:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 46
    .line 47
    invoke-virtual {p2, p3}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->c(Lgop;)V

    .line 48
    .line 49
    .line 50
    return-void
.end method


# virtual methods
.method public final a(ILofk;)V
    .locals 6

    .line 1
    iget v0, p0, Ljgh;->e:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iget-object v1, p2, Lofk;->c:Ljava/lang/String;

    .line 6
    .line 7
    iget v3, p2, Lofk;->a:I

    .line 8
    .line 9
    iget-object v4, p2, Lofk;->b:Ljava/lang/String;

    .line 10
    .line 11
    new-instance v0, Lgot;

    .line 12
    .line 13
    sget-object v2, Lgoy;->f:Lgoy;

    .line 14
    .line 15
    move-object v5, v1

    .line 16
    invoke-direct/range {v0 .. v5}, Lgot;-><init>(Ljava/lang/String;Lgoy;ILjava/lang/String;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    iget-object p2, p0, Ljgh;->d:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

    .line 20
    .line 21
    invoke-virtual {p2, v0}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;->a(Lgoz;)V

    .line 22
    .line 23
    .line 24
    iput p1, p0, Ljgh;->e:I

    .line 25
    .line 26
    :cond_0
    return-void
.end method
