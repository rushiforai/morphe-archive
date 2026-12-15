.class public final Lqlb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Z

.field final synthetic b:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;Z)V
    .locals 0

    .line 1
    iput-boolean p2, p0, Lqlb;->a:Z

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqlb;->b:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 5

    .line 1
    const-string v0, "ModuleManager.java"

    .line 2
    .line 3
    check-cast p1, Lqkk;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Lqlb;->b:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;

    .line 8
    .line 9
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->moduleDef:Lqkv;

    .line 10
    .line 11
    iget-object v1, v1, Lqkv;->a:Ljava/lang/Class;

    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    :try_start_0
    invoke-interface {p1}, Lqkk;->gc()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lqlb;->b:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;

    .line 20
    .line 21
    iget-boolean p0, p0, Lqlb;->a:Z

    .line 22
    .line 23
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->moduleDef:Lqkv;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :catch_0
    move-exception v1

    .line 27
    :try_start_1
    sget-object v2, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Lxhd;

    .line 34
    .line 35
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Lxhd;

    .line 40
    .line 41
    const-string v2, "com/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo$2"

    .line 42
    .line 43
    const-string v3, "onSuccess"

    .line 44
    .line 45
    const/16 v4, 0x3a3

    .line 46
    .line 47
    invoke-interface {v1, v2, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lxhd;

    .line 52
    .line 53
    const-string v1, "Failed to destroy module %s"

    .line 54
    .line 55
    iget-object v2, p0, Lqlb;->b:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;

    .line 56
    .line 57
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->moduleDef:Lqkv;

    .line 58
    .line 59
    iget-object v2, v2, Lqkv;->a:Ljava/lang/Class;

    .line 60
    .line 61
    invoke-virtual {v2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 66
    .line 67
    .line 68
    iget-object v0, p0, Lqlb;->b:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;

    .line 69
    .line 70
    iget-boolean p0, p0, Lqlb;->a:Z

    .line 71
    .line 72
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->moduleDef:Lqkv;

    .line 73
    .line 74
    :goto_0
    iget-object v1, v0, Lqkv;->a:Ljava/lang/Class;

    .line 75
    .line 76
    iget-object v0, v0, Lqkv;->b:Ljava/lang/Class;

    .line 77
    .line 78
    invoke-static {v1, v0, p1, p0}, Lqky;->a(Ljava/lang/Class;Ljava/lang/Class;Lqkk;Z)V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :catchall_0
    move-exception v0

    .line 83
    iget-object v1, p0, Lqlb;->b:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;

    .line 84
    .line 85
    iget-boolean p0, p0, Lqlb;->a:Z

    .line 86
    .line 87
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->moduleDef:Lqkv;

    .line 88
    .line 89
    iget-object v2, v1, Lqkv;->a:Ljava/lang/Class;

    .line 90
    .line 91
    iget-object v1, v1, Lqkv;->b:Ljava/lang/Class;

    .line 92
    .line 93
    invoke-static {v2, v1, p1, p0}, Lqky;->a(Ljava/lang/Class;Ljava/lang/Class;Lqkk;Z)V

    .line 94
    .line 95
    .line 96
    throw v0

    .line 97
    :cond_0
    :goto_1
    return-void
.end method
