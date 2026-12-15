.class public final synthetic Ljmh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgpl;


# instance fields
.field public final synthetic a:Lqzm;

.field public final synthetic b:Lqhw;


# direct methods
.method public synthetic constructor <init>(Lqzm;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljmh;->a:Lqzm;

    .line 5
    .line 6
    iput-object p2, p0, Ljmh;->b:Lqhw;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lgpk;Z)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Lgpk;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    if-ne v0, v1, :cond_1

    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Ljmh;->a:Lqzm;

    .line 11
    .line 12
    iget v2, p1, Lgpk;->e:I

    .line 13
    .line 14
    const-string v3, "pref_key_gif_simplified_header_state"

    .line 15
    .line 16
    invoke-virtual {v0, v3, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 17
    .line 18
    .line 19
    if-eqz p2, :cond_1

    .line 20
    .line 21
    iget-object p0, p0, Ljmh;->b:Lqhw;

    .line 22
    .line 23
    sget-object p2, Lgyn;->F:Lgyn;

    .line 24
    .line 25
    sget-object v0, Lxqp;->a:Lxqp;

    .line 26
    .line 27
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v2, Lxqp;

    .line 37
    .line 38
    const/4 v3, 0x2

    .line 39
    iput v3, v2, Lxqp;->c:I

    .line 40
    .line 41
    iget v3, v2, Lxqp;->b:I

    .line 42
    .line 43
    or-int/2addr v3, v1

    .line 44
    iput v3, v2, Lxqp;->b:I

    .line 45
    .line 46
    invoke-virtual {p1}, Lgpk;->b()I

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    invoke-virtual {v0}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast v2, Lxqp;

    .line 56
    .line 57
    add-int/lit8 p1, p1, -0x1

    .line 58
    .line 59
    iput p1, v2, Lxqp;->s:I

    .line 60
    .line 61
    iget p1, v2, Lxqp;->b:I

    .line 62
    .line 63
    const/high16 v3, 0x80000

    .line 64
    .line 65
    or-int/2addr p1, v3

    .line 66
    iput p1, v2, Lxqp;->b:I

    .line 67
    .line 68
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    new-array v0, v1, [Ljava/lang/Object;

    .line 73
    .line 74
    const/4 v1, 0x0

    .line 75
    aput-object p1, v0, v1

    .line 76
    .line 77
    invoke-interface {p0, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    :cond_1
    return-void
.end method
