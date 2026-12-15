.class public final synthetic Lphr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltuw;


# instance fields
.field public final synthetic a:Lqer;

.field public final synthetic b:Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

.field public final synthetic c:I

.field public final synthetic d:Lwza;

.field public final synthetic e:Lysr;


# direct methods
.method public synthetic constructor <init>(Lqer;Lysr;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;ILwza;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lphr;->a:Lqer;

    .line 5
    .line 6
    iput-object p2, p0, Lphr;->e:Lysr;

    .line 7
    .line 8
    iput-object p3, p0, Lphr;->b:Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 9
    .line 10
    iput p4, p0, Lphr;->c:I

    .line 11
    .line 12
    iput-object p5, p0, Lphr;->d:Lwza;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ltux;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lphr;->a:Lqer;

    .line 2
    .line 3
    invoke-virtual {v0}, Lqer;->g()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lphr;->e:Lysr;

    .line 7
    .line 8
    iput-object v1, v0, Lqer;->B:Lysr;

    .line 9
    .line 10
    invoke-virtual {v0, p1}, Lqer;->e(Ltux;)V

    .line 11
    .line 12
    .line 13
    iget-object p1, p0, Lphr;->b:Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 14
    .line 15
    iget v1, p0, Lphr;->c:I

    .line 16
    .line 17
    invoke-static {v0, p1, v1}, Lphv;->a(Lqer;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;I)V

    .line 18
    .line 19
    .line 20
    new-instance p1, Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Lqer;->a:Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    const/4 v3, 0x0

    .line 36
    if-eqz v2, :cond_2

    .line 37
    .line 38
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 43
    .line 44
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 45
    .line 46
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    if-lez v4, :cond_0

    .line 51
    .line 52
    move-object v3, v2

    .line 53
    :cond_0
    if-eqz v3, :cond_1

    .line 54
    .line 55
    invoke-interface {p1, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    :cond_1
    goto :goto_0

    .line 59
    :cond_2
    iget-object p0, p0, Lphr;->d:Lwza;

    .line 60
    .line 61
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-nez v1, :cond_3

    .line 66
    .line 67
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-eqz v1, :cond_4

    .line 76
    .line 77
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    check-cast v1, Ljava/lang/String;

    .line 82
    .line 83
    invoke-virtual {v0, v1}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    invoke-virtual {p0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_3
    invoke-virtual {v0, v3}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 96
    .line 97
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 98
    .line 99
    invoke-virtual {p0, v0, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    :cond_4
    return-void
.end method
