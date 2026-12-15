.class public final synthetic Lkrj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z


# direct methods
.method public synthetic constructor <init>(ZI)V
    .locals 0

    .line 1
    iput p2, p0, Lkrj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-boolean p1, p0, Lkrj;->a:Z

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lkrj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-boolean p0, p0, Lkrj;->a:Z

    .line 9
    .line 10
    const-string v0, "pk_simulator_layout_banner"

    .line 11
    .line 12
    invoke-static {v0, v1, p0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object v0, Lisv;->a:Lxhg;

    .line 17
    .line 18
    invoke-static {}, Litq;->d()Litq;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    iget-boolean p0, p0, Lkrj;->a:Z

    .line 25
    .line 26
    sget-object v2, Letc;->a:Letc;

    .line 27
    .line 28
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-virtual {v2}, Laawz;->O()V

    .line 33
    .line 34
    .line 35
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 36
    .line 37
    check-cast v3, Letc;

    .line 38
    .line 39
    iput-boolean p0, v3, Letc;->b:Z

    .line 40
    .line 41
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Letc;

    .line 46
    .line 47
    sget-object v2, Lkzc;->a:Lkzc;

    .line 48
    .line 49
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    sget-object v3, Lkxv;->a:Lkxv;

    .line 54
    .line 55
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    invoke-virtual {v3}, Laawz;->O()V

    .line 60
    .line 61
    .line 62
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 63
    .line 64
    check-cast v4, Lkxv;

    .line 65
    .line 66
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    iput-object p0, v4, Lkxv;->c:Letc;

    .line 70
    .line 71
    iget p0, v4, Lkxv;->b:I

    .line 72
    .line 73
    or-int/2addr p0, v1

    .line 74
    iput p0, v4, Lkxv;->b:I

    .line 75
    .line 76
    invoke-virtual {v2}, Laawz;->O()V

    .line 77
    .line 78
    .line 79
    iget-object p0, v2, Laawz;->b:Laaxe;

    .line 80
    .line 81
    check-cast p0, Lkzc;

    .line 82
    .line 83
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    check-cast v1, Lkxv;

    .line 88
    .line 89
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    iput-object v1, p0, Lkzc;->c:Ljava/lang/Object;

    .line 93
    .line 94
    const/4 v1, 0x4

    .line 95
    iput v1, p0, Lkzc;->b:I

    .line 96
    .line 97
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    check-cast p0, Lkzc;

    .line 102
    .line 103
    iget-object v0, v0, Litq;->e:Lacsc;

    .line 104
    .line 105
    invoke-interface {v0, p0}, Lacsc;->c(Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_1
    sget-object v0, Lkrl;->a:Lxhg;

    .line 110
    .line 111
    iget-boolean p0, p0, Lkrj;->a:Z

    .line 112
    .line 113
    invoke-static {p0}, Lkpr;->b(Z)V

    .line 114
    .line 115
    .line 116
    :cond_2
    :goto_0
    return-void
.end method
