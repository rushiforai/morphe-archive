.class public final Lihz;
.super Lpaf;
.source "PG"


# instance fields
.field final synthetic a:Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;Lpac;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lihz;->a:Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lpaf;-><init>(Lpac;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final x(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lihz;->a:Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 2
    .line 3
    invoke-static {v0}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->P(Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->x:Lgcm;

    .line 7
    .line 8
    invoke-virtual {v0}, Lgcm;->i()V

    .line 9
    .line 10
    .line 11
    invoke-super {p0, p1}, Lpaf;->x(Z)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
