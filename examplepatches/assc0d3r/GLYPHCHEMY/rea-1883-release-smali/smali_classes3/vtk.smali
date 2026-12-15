.class public final synthetic Lvtk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p3, p0, Lvtk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvtk;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lvtk;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lweu;Landroid/view/View$OnClickListener;I)V
    .locals 0

    .line 11
    iput p3, p0, Lvtk;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvtk;->a:Ljava/lang/Object;

    iput-object p2, p0, Lvtk;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 3

    .line 1
    iget v0, p0, Lvtk;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lvtk;->b:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-interface {v0, p1}, Landroid/view/View$OnClickListener;->onClick(Landroid/view/View;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lvtk;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lwes;

    .line 19
    .line 20
    invoke-virtual {p0, v1}, Lwes;->d(I)V

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_0
    new-instance p1, Ladnf;

    .line 25
    .line 26
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Lvtk;->b:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v0, Lvqn;

    .line 32
    .line 33
    invoke-virtual {v0}, Lvqn;->g()V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0}, Lvqn;->a()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    iget-object p0, p0, Lvtk;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Ljava/lang/String;

    .line 43
    .line 44
    invoke-static {p1, v0, p0}, Lswj;->n(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    new-instance p1, Ladnf;

    .line 49
    .line 50
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 51
    .line 52
    .line 53
    iget-object v0, p0, Lvtk;->b:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast v0, Lvte;

    .line 56
    .line 57
    invoke-virtual {v0}, Lvte;->f()V

    .line 58
    .line 59
    .line 60
    iget-object v0, v0, Lvte;->u:Landroid/app/Activity;

    .line 61
    .line 62
    iget-object p0, p0, Lvtk;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Ljava/lang/String;

    .line 65
    .line 66
    invoke-static {p1, v0, p0}, Lswj;->n(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_2
    new-instance p1, Ladnf;

    .line 71
    .line 72
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 73
    .line 74
    .line 75
    iget-object v0, p0, Lvtk;->b:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast v0, Lvqn;

    .line 78
    .line 79
    const/4 v1, 0x6

    .line 80
    invoke-virtual {v0, v1}, Lvqn;->m(I)V

    .line 81
    .line 82
    .line 83
    iget-object v1, v0, Lvqn;->i:Landroid/widget/LinearLayout;

    .line 84
    .line 85
    invoke-static {v1}, Lvrk;->h(Landroid/view/View;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v0}, Lvqn;->c()Ljava/util/Set;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    if-eqz v2, :cond_3

    .line 101
    .line 102
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    check-cast v2, Lvth;

    .line 107
    .line 108
    invoke-interface {v2}, Lvth;->az()V

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_3
    iget-object p0, p0, Lvtk;->a:Ljava/lang/Object;

    .line 113
    .line 114
    invoke-virtual {v0}, Lvqn;->a()Landroid/content/Context;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast p0, Ljava/lang/String;

    .line 119
    .line 120
    invoke-static {p1, v0, p0}, Lswj;->m(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    :goto_1
    return-void
.end method
