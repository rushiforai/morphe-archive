.class public final synthetic Lumj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Lumj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lumj;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Lumj;->a:Z

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(ZLjava/lang/String;I)V
    .locals 0

    .line 11
    iput p3, p0, Lumj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-boolean p1, p0, Lumj;->a:Z

    iput-object p2, p0, Lumj;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Lumj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    check-cast p1, Ljava/lang/Void;

    .line 9
    .line 10
    iget-boolean p1, p0, Lumj;->a:Z

    .line 11
    .line 12
    iget-object p0, p0, Lumj;->b:Ljava/lang/Object;

    .line 13
    .line 14
    sget-object v0, Lyqc;->d:Lyqc;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    check-cast p0, Lvfx;

    .line 20
    .line 21
    invoke-virtual {p0}, Lvfx;->b()Lvdy;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    iget-boolean p1, p0, Lvdy;->e:Z

    .line 26
    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    new-instance p1, Laaxn;

    .line 30
    .line 31
    iget-object p0, p0, Lvdy;->i:Laaxl;

    .line 32
    .line 33
    sget-object v3, Lvdy;->a:Laaxm;

    .line 34
    .line 35
    invoke-direct {p1, p0, v3}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 36
    .line 37
    .line 38
    invoke-interface {p1, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    if-eqz p0, :cond_1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    check-cast p0, Lvfx;

    .line 46
    .line 47
    invoke-virtual {p0}, Lvfx;->a()Lvdx;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    iget-boolean p1, p0, Lvdx;->e:Z

    .line 52
    .line 53
    if-eqz p1, :cond_1

    .line 54
    .line 55
    new-instance p1, Laaxn;

    .line 56
    .line 57
    iget-object p0, p0, Lvdx;->j:Laaxl;

    .line 58
    .line 59
    sget-object v3, Lvdx;->a:Laaxm;

    .line 60
    .line 61
    invoke-direct {p1, p0, v3}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 62
    .line 63
    .line 64
    invoke-interface {p1, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    if-nez p0, :cond_2

    .line 69
    .line 70
    :cond_1
    move v1, v2

    .line 71
    :cond_2
    :goto_0
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_2

    .line 76
    :cond_3
    check-cast p1, Ljava/lang/Void;

    .line 77
    .line 78
    iget-boolean p1, p0, Lumj;->a:Z

    .line 79
    .line 80
    iget-object p0, p0, Lumj;->b:Ljava/lang/Object;

    .line 81
    .line 82
    if-eqz p1, :cond_4

    .line 83
    .line 84
    check-cast p0, Lsxy;

    .line 85
    .line 86
    iget-object p0, p0, Lsxy;->f:Ltad;

    .line 87
    .line 88
    invoke-interface {p0}, Ltad;->m()V

    .line 89
    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_4
    check-cast p0, Lsxy;

    .line 93
    .line 94
    iget-object p0, p0, Lsxy;->f:Ltad;

    .line 95
    .line 96
    invoke-interface {p0}, Ltad;->l()V

    .line 97
    .line 98
    .line 99
    :goto_1
    const/4 p0, 0x0

    .line 100
    goto :goto_2

    .line 101
    :cond_5
    check-cast p1, Ljava/lang/String;

    .line 102
    .line 103
    iget-boolean v0, p0, Lumj;->a:Z

    .line 104
    .line 105
    if-eqz v0, :cond_6

    .line 106
    .line 107
    iget-object p0, p0, Lumj;->b:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast p0, Ljava/lang/String;

    .line 110
    .line 111
    invoke-static {p0, p1}, Lulc;->h(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    goto :goto_2

    .line 116
    :cond_6
    move-object p0, p1

    .line 117
    :goto_2
    return-object p0
.end method
