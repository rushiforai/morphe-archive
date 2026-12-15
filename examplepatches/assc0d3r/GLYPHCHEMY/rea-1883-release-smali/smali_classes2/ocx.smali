.class final Locx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lycb;

.field final synthetic b:Locn;

.field final synthetic c:Locz;

.field final synthetic d:Lpix;

.field final synthetic e:Ljava/lang/String;

.field final synthetic f:Lodb;


# direct methods
.method public constructor <init>(Lodb;Lycb;Locn;Locz;Lpix;Ljava/lang/String;)V
    .locals 0

    .line 1
    iput-object p2, p0, Locx;->a:Lycb;

    .line 2
    .line 3
    iput-object p3, p0, Locx;->b:Locn;

    .line 4
    .line 5
    iput-object p4, p0, Locx;->c:Locz;

    .line 6
    .line 7
    iput-object p5, p0, Locx;->d:Lpix;

    .line 8
    .line 9
    iput-object p6, p0, Locx;->e:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Locx;->f:Lodb;

    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 1

    .line 1
    iget-object p1, p0, Locx;->f:Lodb;

    .line 2
    .line 3
    iget-object v0, p1, Lodb;->f:Lycb;

    .line 4
    .line 5
    iget-object p0, p0, Locx;->a:Lycb;

    .line 6
    .line 7
    if-ne v0, p0, :cond_0

    .line 8
    .line 9
    invoke-static {p1}, Lodb;->l(Lodb;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 4

    .line 1
    iget-object v0, p0, Locx;->f:Lodb;

    .line 2
    .line 3
    check-cast p1, Loda;

    .line 4
    .line 5
    iget-object v1, v0, Lodb;->f:Lycb;

    .line 6
    .line 7
    iget-object v2, p0, Locx;->a:Lycb;

    .line 8
    .line 9
    if-ne v1, v2, :cond_2

    .line 10
    .line 11
    invoke-static {v0}, Lodb;->l(Lodb;)V

    .line 12
    .line 13
    .line 14
    iget-object v1, p1, Loda;->b:Lpix;

    .line 15
    .line 16
    iput-object v1, v0, Lodb;->g:Lpix;

    .line 17
    .line 18
    iget-object p1, p1, Loda;->a:Lpix;

    .line 19
    .line 20
    if-eqz p1, :cond_2

    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    iget-object v0, v1, Lpix;->a:Lskw;

    .line 25
    .line 26
    iget-object p1, p1, Lpix;->a:Lskw;

    .line 27
    .line 28
    invoke-virtual {v0, p1}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_1

    .line 33
    .line 34
    iget-object p1, p0, Locx;->d:Lpix;

    .line 35
    .line 36
    if-eqz p1, :cond_0

    .line 37
    .line 38
    iget-object p1, p0, Locx;->b:Locn;

    .line 39
    .line 40
    iget-object p0, p0, Locx;->c:Locz;

    .line 41
    .line 42
    invoke-virtual {p1, p0, v1}, Locn;->d(Locz;Lpix;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    iget-object p1, p0, Locx;->e:Ljava/lang/String;

    .line 47
    .line 48
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    if-nez p1, :cond_2

    .line 53
    .line 54
    iget-object p1, p0, Locx;->b:Locn;

    .line 55
    .line 56
    iget-object p0, p0, Locx;->c:Locz;

    .line 57
    .line 58
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    sget-object v1, Locn;->b:Lj$/time/Duration;

    .line 63
    .line 64
    invoke-virtual {v0, v1}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-static {v0}, Laatr;->g(Lj$/time/Instant;)Laazg;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    new-instance v1, Lnvh;

    .line 73
    .line 74
    const/4 v2, 0x3

    .line 75
    const/4 v3, 0x0

    .line 76
    invoke-direct {v1, p0, v0, v2, v3}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {p1, v1}, Locn;->b(Lwqz;)Lycb;

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_1
    sget-object p1, Lodb;->a:Lxhg;

    .line 84
    .line 85
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    check-cast p1, Lxhd;

    .line 90
    .line 91
    const/16 v0, 0x1e8

    .line 92
    .line 93
    const-string v1, "DynamicLanguageSetterModule.java"

    .line 94
    .line 95
    const-string v2, "com/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule$4"

    .line 96
    .line 97
    const-string v3, "onSuccess"

    .line 98
    .line 99
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    check-cast p1, Lxhd;

    .line 104
    .line 105
    const-string v0, "Clear the dynamic language, the stored temporary entry isn\'t enabled successfully"

    .line 106
    .line 107
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    iget-object p1, p0, Locx;->b:Locn;

    .line 111
    .line 112
    iget-object p0, p0, Locx;->c:Locz;

    .line 113
    .line 114
    new-instance v0, Locl;

    .line 115
    .line 116
    const/4 v1, 0x2

    .line 117
    invoke-direct {v0, p0, v1}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p1, v0}, Locn;->b(Lwqz;)Lycb;

    .line 121
    .line 122
    .line 123
    :cond_2
    :goto_0
    return-void
.end method
