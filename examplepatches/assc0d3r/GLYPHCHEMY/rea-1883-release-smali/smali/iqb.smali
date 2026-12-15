.class final Liqb;
.super Lsgq;
.source "PG"


# instance fields
.field final synthetic a:Liqf;


# direct methods
.method public constructor <init>(Liqf;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liqb;->a:Liqf;

    .line 5
    .line 6
    invoke-direct {p0}, Lsgq;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 5

    .line 1
    iget-object p0, p0, Liqb;->a:Liqf;

    .line 2
    .line 3
    invoke-virtual {p0}, Liqf;->b()Lisn;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Litj;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x112

    .line 16
    .line 17
    const-string v2, "NgaDataShareClient.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 20
    .line 21
    const-string v4, "clearData"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "clearData() [SDG]"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    sget-object v0, Labhl;->a:Labhl;

    .line 35
    .line 36
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    move-object v1, p0

    .line 41
    check-cast v1, Litj;

    .line 42
    .line 43
    iget-object v2, v1, Litj;->h:Landroid/content/Context;

    .line 44
    .line 45
    const/4 v3, 0x0

    .line 46
    invoke-static {v2, v3}, Litj;->d(Landroid/content/Context;Ljava/lang/String;)Labmu;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-virtual {v0}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast v3, Labhl;

    .line 56
    .line 57
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    iput-object v2, v3, Labhl;->c:Labmu;

    .line 61
    .line 62
    iget v2, v3, Labhl;->b:I

    .line 63
    .line 64
    or-int/lit8 v2, v2, 0x1

    .line 65
    .line 66
    iput v2, v3, Labhl;->b:I

    .line 67
    .line 68
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    check-cast v0, Labhl;

    .line 73
    .line 74
    new-instance v2, Liov;

    .line 75
    .line 76
    const/16 v3, 0xe

    .line 77
    .line 78
    invoke-direct {v2, p0, v0, v3}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v1, v4, v2}, Litj;->f(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 82
    .line 83
    .line 84
    return-void
.end method
