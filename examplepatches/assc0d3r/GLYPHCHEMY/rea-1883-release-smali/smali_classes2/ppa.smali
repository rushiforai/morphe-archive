.class public final synthetic Lppa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Lqge;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;

.field public final synthetic g:Ljava/lang/Object;

.field public final synthetic h:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lhqc;Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;I)V
    .locals 0

    .line 1
    iput p9, p0, Lppa;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lppa;->f:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lppa;->e:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lppa;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lppa;->h:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Lppa;->b:Lqge;

    .line 15
    .line 16
    iput-object p6, p0, Lppa;->a:Ljava/lang/String;

    .line 17
    .line 18
    iput-object p7, p0, Lppa;->g:Ljava/lang/Object;

    .line 19
    .line 20
    iput-object p8, p0, Lppa;->c:Ljava/lang/Object;

    .line 21
    .line 22
    return-void
.end method

.method public synthetic constructor <init>(Lppb;Lpnu;Landroid/view/View;Landroid/view/View;Ljava/lang/String;Lqge;Ljava/lang/String;Lqge;I)V
    .locals 0

    .line 23
    iput p9, p0, Lppa;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lppa;->c:Ljava/lang/Object;

    iput-object p2, p0, Lppa;->d:Ljava/lang/Object;

    iput-object p3, p0, Lppa;->e:Ljava/lang/Object;

    iput-object p4, p0, Lppa;->f:Ljava/lang/Object;

    iput-object p5, p0, Lppa;->g:Ljava/lang/Object;

    iput-object p6, p0, Lppa;->h:Ljava/lang/Object;

    iput-object p7, p0, Lppa;->a:Ljava/lang/String;

    iput-object p8, p0, Lppa;->b:Lqge;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget v0, p0, Lppa;->$cid:I

    .line 2
    .line 3
    iget-object v8, p0, Lppa;->c:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lppa;->g:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object v6, p0, Lppa;->a:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v5, p0, Lppa;->b:Lqge;

    .line 12
    .line 13
    iget-object v1, p0, Lppa;->h:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v3, p0, Lppa;->d:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v2, p0, Lppa;->e:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object p0, p0, Lppa;->f:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lhqc;

    .line 22
    .line 23
    check-cast v2, Landroid/content/Context;

    .line 24
    .line 25
    move-object v4, v1

    .line 26
    check-cast v4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 27
    .line 28
    move-object v7, v0

    .line 29
    check-cast v7, Lysr;

    .line 30
    .line 31
    move-object v1, p0

    .line 32
    invoke-virtual/range {v1 .. v8}, Lhqc;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    check-cast v8, Lppb;

    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    iput-object v0, v8, Lppb;->a:Ljava/lang/Runnable;

    .line 40
    .line 41
    iget-object v0, p0, Lppa;->d:Ljava/lang/Object;

    .line 42
    .line 43
    invoke-interface {v0}, Lpnu;->b()V

    .line 44
    .line 45
    .line 46
    iput-object v0, v8, Lppb;->b:Lpnu;

    .line 47
    .line 48
    iget-object v7, v8, Lppb;->d:Ljava/lang/Runnable;

    .line 49
    .line 50
    iget-object v6, p0, Lppa;->b:Lqge;

    .line 51
    .line 52
    iget-object v5, p0, Lppa;->a:Ljava/lang/String;

    .line 53
    .line 54
    iget-object v1, p0, Lppa;->h:Ljava/lang/Object;

    .line 55
    .line 56
    iget-object v2, p0, Lppa;->g:Ljava/lang/Object;

    .line 57
    .line 58
    iget-object v3, p0, Lppa;->f:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object p0, p0, Lppa;->e:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast p0, Landroid/view/View;

    .line 63
    .line 64
    check-cast v3, Landroid/view/View;

    .line 65
    .line 66
    check-cast v2, Ljava/lang/String;

    .line 67
    .line 68
    move-object v4, v1

    .line 69
    check-cast v4, Lqge;

    .line 70
    .line 71
    move-object v1, v3

    .line 72
    move-object v3, v2

    .line 73
    move-object v2, v1

    .line 74
    move-object v1, p0

    .line 75
    invoke-interface/range {v0 .. v7}, Lpnu;->d(Landroid/view/View;Landroid/view/View;Ljava/lang/String;Lqge;Ljava/lang/String;Lqge;Ljava/lang/Runnable;)Z

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    if-nez p0, :cond_1

    .line 80
    .line 81
    iget-object p0, v8, Lppb;->d:Ljava/lang/Runnable;

    .line 82
    .line 83
    if-eqz p0, :cond_1

    .line 84
    .line 85
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 86
    .line 87
    .line 88
    :cond_1
    :goto_0
    return-void
.end method
