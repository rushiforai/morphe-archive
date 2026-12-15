.class public final Lhhg;
.super Lpaf;
.source "PG"


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

.field final synthetic b:Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HybridHandwritingImeWrapper;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HybridHandwritingImeWrapper;Lpac;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V
    .locals 0

    .line 1
    iput-object p3, p0, Lhhg;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhhg;->b:Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HybridHandwritingImeWrapper;

    .line 7
    .line 8
    invoke-direct {p0, p2}, Lpaf;-><init>(Lpac;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final e(Ljava/lang/CharSequence;I)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lpaf;->e(Ljava/lang/CharSequence;I)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lhhg;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 5
    .line 6
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lhhg;->b:Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HybridHandwritingImeWrapper;

    .line 11
    .line 12
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HybridHandwritingImeWrapper;->H:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 13
    .line 14
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 15
    .line 16
    if-nez p1, :cond_0

    .line 17
    .line 18
    invoke-super {p0}, Lpaf;->j()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhhg;->b:Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HybridHandwritingImeWrapper;

    .line 2
    .line 3
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HybridHandwritingImeWrapper;->a:Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;

    .line 4
    .line 5
    iget-object v2, p0, Lhhg;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 6
    .line 7
    iget-boolean v2, v2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 8
    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HybridHandwritingImeWrapper;->H:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 12
    .line 13
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->m:Ljava/lang/CharSequence;

    .line 20
    .line 21
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-nez v2, :cond_0

    .line 26
    .line 27
    invoke-virtual {v1, v0}, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->z(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const/4 v1, 0x1

    .line 32
    invoke-super {p0, v0, v1}, Lpaf;->e(Ljava/lang/CharSequence;I)V

    .line 33
    .line 34
    .line 35
    :cond_0
    invoke-super {p0}, Lpaf;->j()V

    .line 36
    .line 37
    .line 38
    return-void
.end method
