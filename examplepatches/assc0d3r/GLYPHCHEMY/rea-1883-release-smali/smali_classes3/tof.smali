.class public final Ltof;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcqh;


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

.field private final b:Lcqh;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;Lcqh;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltof;->a:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Ltof;->b:Lcqh;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Ltof;->b:Lcqh;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lcqh;->a(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(IFI)V
    .locals 1

    .line 1
    iget-object v0, p0, Ltof;->b:Lcqh;

    .line 2
    .line 3
    iget-object p0, p0, Ltof;->a:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;->B(I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-interface {v0, p0, p2, p3}, Lcqh;->b(IFI)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final c(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Ltof;->b:Lcqh;

    .line 2
    .line 3
    iget-object p0, p0, Ltof;->a:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;->B(I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-interface {v0, p0}, Lcqh;->c(I)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
