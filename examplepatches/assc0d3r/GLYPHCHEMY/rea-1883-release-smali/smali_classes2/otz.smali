.class public final synthetic Lotz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Loua;

.field public final synthetic b:Ljava/util/function/Function;

.field public final synthetic c:Lj$/util/Optional;

.field public final synthetic d:Landroid/view/inputmethod/EditorInfo;

.field public final synthetic e:Ljava/util/function/Function;


# direct methods
.method public synthetic constructor <init>(Loua;Ljava/util/function/Function;Lj$/util/Optional;Landroid/view/inputmethod/EditorInfo;Ljava/util/function/Function;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lotz;->a:Loua;

    .line 5
    .line 6
    iput-object p2, p0, Lotz;->b:Ljava/util/function/Function;

    .line 7
    .line 8
    iput-object p3, p0, Lotz;->c:Lj$/util/Optional;

    .line 9
    .line 10
    iput-object p4, p0, Lotz;->d:Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    iput-object p5, p0, Lotz;->e:Ljava/util/function/Function;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget-object v0, p0, Lotz;->a:Loua;

    .line 2
    .line 3
    iget-object v1, p0, Lotz;->b:Ljava/util/function/Function;

    .line 4
    .line 5
    move-object v3, p1

    .line 6
    check-cast v3, Lscn;

    .line 7
    .line 8
    iget-object v4, p0, Lotz;->c:Lj$/util/Optional;

    .line 9
    .line 10
    iget-object v8, p0, Lotz;->d:Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    iget-object p0, p0, Lotz;->e:Ljava/util/function/Function;

    .line 13
    .line 14
    const-string p1, "HistoryContextReader.java"

    .line 15
    .line 16
    :try_start_0
    new-instance v2, Ltdz;

    .line 17
    .line 18
    iget-object v5, v0, Loua;->d:Lwsj;

    .line 19
    .line 20
    iget-object v6, v0, Loua;->f:Lppj;

    .line 21
    .line 22
    iget-object v7, v0, Loua;->e:Lotv;

    .line 23
    .line 24
    invoke-direct/range {v2 .. v8}, Ltdz;-><init>(Lscn;Lj$/util/Optional;Lwsj;Lppj;Lotv;Landroid/view/inputmethod/EditorInfo;)V

    .line 25
    .line 26
    .line 27
    invoke-static {v1, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    goto :goto_0

    .line 32
    :catchall_0
    move-exception v0

    .line 33
    :try_start_1
    sget-object v1, Loua;->a:Lxhg;

    .line 34
    .line 35
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Lxhd;

    .line 40
    .line 41
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    check-cast v1, Lxhd;

    .line 46
    .line 47
    const-string v2, "com/google/android/libraries/inputmethod/genai/context/HistoryContextReader"

    .line 48
    .line 49
    const-string v4, "readWithSession"

    .line 50
    .line 51
    const/16 v5, 0x74

    .line 52
    .line 53
    invoke-interface {v1, v2, v4, v5, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lxhd;

    .line 58
    .line 59
    const-string v1, "Exception while reading history."

    .line 60
    .line 61
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    invoke-static {p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 68
    :goto_0
    invoke-virtual {v3}, Lscn;->close()V

    .line 69
    .line 70
    .line 71
    return-object p0

    .line 72
    :catchall_1
    move-exception v0

    .line 73
    move-object p0, v0

    .line 74
    invoke-virtual {v3}, Lscn;->close()V

    .line 75
    .line 76
    .line 77
    throw p0
.end method
