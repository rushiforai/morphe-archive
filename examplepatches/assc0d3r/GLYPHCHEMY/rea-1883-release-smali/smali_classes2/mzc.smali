.class final Lmzc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmum;


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field final synthetic b:Lmze;


# direct methods
.method public constructor <init>(Lmze;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lmzc;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmzc;->b:Lmze;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lmvd;)Lmvd;
    .locals 2

    .line 1
    iget-object p0, p0, Lmzc;->b:Lmze;

    .line 2
    .line 3
    iget-object v0, p0, Lmze;->k:Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "empty_access_point"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lmze;->k:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Lmuf;->c(Ljava/lang/String;)Lmvd;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 v0, 0x0

    .line 21
    :goto_0
    invoke-virtual {p0, p1}, Lmze;->K(Lmvd;)V

    .line 22
    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-virtual {p0, p1, v1}, Lmuf;->g(Lmvd;Z)V

    .line 26
    .line 27
    .line 28
    return-object v0
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmzc;->b:Lmze;

    .line 2
    .line 3
    iget-object p0, p0, Lmzc;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 4
    .line 5
    iget-object v1, v0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 6
    .line 7
    if-ne p0, v1, :cond_1

    .line 8
    .line 9
    iget-object v1, v0, Lmuf;->f:Lmvd;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0, p0, v1}, Lmuf;->w(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v0, 0x0

    .line 22
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 23
    .line 24
    .line 25
    :cond_1
    :goto_0
    return-void
.end method

.method public final c(Lmvd;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmzc;->b:Lmze;

    .line 2
    .line 3
    iget-object v1, v0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 4
    .line 5
    iget-object p0, p0, Lmzc;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 6
    .line 7
    if-ne v1, p0, :cond_2

    .line 8
    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    iget-object p1, v0, Lmuf;->f:Lmvd;

    .line 12
    .line 13
    :cond_0
    const v1, 0x7f0e0762

    .line 14
    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    new-instance v2, Lqgs;

    .line 19
    .line 20
    invoke-direct {v2}, Lqgs;-><init>()V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, p0, p1}, Lmuf;->w(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-virtual {v2, p1}, Lqgs;->m(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 28
    .line 29
    .line 30
    iput v1, v2, Lqgs;->h:I

    .line 31
    .line 32
    invoke-virtual {v2}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    goto :goto_0

    .line 37
    :cond_1
    new-instance p1, Lqgs;

    .line 38
    .line 39
    invoke-direct {p1}, Lqgs;-><init>()V

    .line 40
    .line 41
    .line 42
    iput v1, p1, Lqgs;->h:I

    .line 43
    .line 44
    invoke-virtual {p1}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    :goto_0
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 49
    .line 50
    .line 51
    :cond_2
    return-void
.end method
