.class public final synthetic Litf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Litj;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Z

.field public final synthetic d:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Litj;Ljava/lang/String;ZLjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Litf;->a:Litj;

    .line 5
    .line 6
    iput-object p2, p0, Litf;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-boolean p3, p0, Litf;->c:Z

    .line 9
    .line 10
    iput-object p4, p0, Litf;->d:Ljava/lang/String;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 7

    .line 1
    iget-boolean v0, p0, Litf;->c:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Labna;->g:Labna;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object v0, Labna;->h:Labna;

    .line 9
    .line 10
    :goto_0
    iget-object v1, p0, Litf;->a:Litj;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Litj;->g(Labna;)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    iget-object v2, p0, Litf;->d:Ljava/lang/String;

    .line 19
    .line 20
    iget-object p0, p0, Litf;->b:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v0}, Labna;->name()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    iget-object v3, v1, Litj;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 26
    .line 27
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    check-cast v3, Lpfx;

    .line 32
    .line 33
    invoke-static {v3, v0, v2}, Litj;->h(Lpfx;Labna;Ljava/lang/String;)Labnb;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-virtual {v3}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v4, Labnb;

    .line 47
    .line 48
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    iget v5, v4, Labnb;->b:I

    .line 52
    .line 53
    const/high16 v6, 0x20000

    .line 54
    .line 55
    or-int/2addr v5, v6

    .line 56
    iput v5, v4, Labnb;->b:I

    .line 57
    .line 58
    iput-object p0, v4, Labnb;->h:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Labnb;

    .line 65
    .line 66
    iget-object v3, v1, Litj;->j:Labso;

    .line 67
    .line 68
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;

    .line 73
    .line 74
    invoke-virtual {v1, v2}, Litj;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    invoke-virtual {v3, p0, v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->a(Labnb;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    iget-object p0, v1, Litj;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 82
    .line 83
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    iget-object p0, v1, Litj;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 87
    .line 88
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    :cond_1
    const/4 p0, 0x0

    .line 92
    return-object p0
.end method
