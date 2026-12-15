.class public final Lftt;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Landroid/util/SparseArray;

.field public c:Z

.field public d:Z

.field public final e:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;Landroid/util/SparseArray;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lftt;->c:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lftt;->d:Z

    .line 8
    .line 9
    iput-object p1, p0, Lftt;->a:Landroid/content/Context;

    .line 10
    .line 11
    iput-object p2, p0, Lftt;->e:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 12
    .line 13
    iput-object p3, p0, Lftt;->b:Landroid/util/SparseArray;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lftt;->c:Z

    .line 3
    .line 4
    iget-boolean v0, p0, Lftt;->d:Z

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Lftt;->d:Z

    .line 10
    .line 11
    iget-object v0, p0, Lftt;->e:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 12
    .line 13
    iget-object p0, p0, Lftt;->b:Landroid/util/SparseArray;

    .line 14
    .line 15
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->B(Landroid/util/SparseArray;)Ljava/util/List;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Lfqz;

    .line 34
    .line 35
    invoke-virtual {v1}, Lfqz;->j()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->y:Landroid/content/Context;

    .line 40
    .line 41
    iget-object v1, v1, Lfqz;->e:Lj$/time/Instant;

    .line 42
    .line 43
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 44
    .line 45
    .line 46
    move-result-wide v4

    .line 47
    invoke-static {v3, v4, v5, v2}, Lfsr;->i(Landroid/content/Context;JLjava/lang/String;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lftt;->c:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iput-boolean v1, p0, Lftt;->d:Z

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const-string v0, "undo_delete_toast"

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-static {v0, v2, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lftt;->a()V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-void
.end method
