.class public final Ltsj;
.super Lacwo;
.source "PG"


# instance fields
.field public a:J

.field public synthetic b:Ljava/lang/Object;

.field final synthetic c:Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;

.field public d:I


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ltsj;->c:Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;

    .line 2
    .line 3
    invoke-direct {p0, p2}, Lacwo;-><init>(Lacvx;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iput-object p1, p0, Ltsj;->b:Ljava/lang/Object;

    .line 2
    .line 3
    iget p1, p0, Ltsj;->d:I

    .line 4
    .line 5
    const/high16 v0, -0x80000000

    .line 6
    .line 7
    or-int/2addr p1, v0

    .line 8
    iput p1, p0, Ltsj;->d:I

    .line 9
    .line 10
    iget-object p1, p0, Ltsj;->c:Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;

    .line 11
    .line 12
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->c(Lacvx;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method
