.class public final synthetic Lkaj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lkao;

.field public final synthetic b:Landroid/view/inputmethod/HandwritingGesture;

.field public final synthetic c:I

.field public final synthetic d:Lmqo;

.field public final synthetic e:Z

.field public final synthetic f:Lpgo;

.field public final synthetic g:I


# direct methods
.method public synthetic constructor <init>(Lkao;Landroid/view/inputmethod/HandwritingGesture;ILmqo;ZLpgo;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkaj;->a:Lkao;

    .line 5
    .line 6
    iput-object p2, p0, Lkaj;->b:Landroid/view/inputmethod/HandwritingGesture;

    .line 7
    .line 8
    iput p3, p0, Lkaj;->c:I

    .line 9
    .line 10
    iput-object p4, p0, Lkaj;->d:Lmqo;

    .line 11
    .line 12
    iput-boolean p5, p0, Lkaj;->e:Z

    .line 13
    .line 14
    iput-object p6, p0, Lkaj;->f:Lpgo;

    .line 15
    .line 16
    iput p7, p0, Lkaj;->g:I

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget-object v0, p0, Lkaj;->b:Landroid/view/inputmethod/HandwritingGesture;

    .line 2
    .line 3
    sget-object v1, Lrlj;->d:Lrlj;

    .line 4
    .line 5
    iget v2, p0, Lkaj;->c:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/16 v3, 0x9

    .line 12
    .line 13
    new-array v3, v3, [Ljava/lang/Object;

    .line 14
    .line 15
    const/4 v4, 0x1

    .line 16
    aput-object v2, v3, v4

    .line 17
    .line 18
    iget-object v2, p0, Lkaj;->d:Lmqo;

    .line 19
    .line 20
    iget-boolean v4, p0, Lkaj;->e:Z

    .line 21
    .line 22
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    const/4 v5, 0x3

    .line 27
    aput-object v4, v3, v5

    .line 28
    .line 29
    iget-object v4, p0, Lkaj;->a:Lkao;

    .line 30
    .line 31
    iget-object v5, v4, Lkao;->q:Ljava/util/ArrayList;

    .line 32
    .line 33
    iget-object v6, p0, Lkaj;->f:Lpgo;

    .line 34
    .line 35
    invoke-virtual {v4}, Lkao;->d()Lpgo;

    .line 36
    .line 37
    .line 38
    move-result-object v7

    .line 39
    const/4 v8, 0x7

    .line 40
    aput-object v7, v3, v8

    .line 41
    .line 42
    iget p0, p0, Lkaj;->g:I

    .line 43
    .line 44
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    const/4 v7, 0x0

    .line 49
    aput-object v0, v3, v7

    .line 50
    .line 51
    const/4 v0, 0x2

    .line 52
    aput-object v2, v3, v0

    .line 53
    .line 54
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 55
    .line 56
    const/4 v2, 0x4

    .line 57
    aput-object v0, v3, v2

    .line 58
    .line 59
    const/4 v0, 0x5

    .line 60
    aput-object v5, v3, v0

    .line 61
    .line 62
    const/4 v0, 0x6

    .line 63
    aput-object v6, v3, v0

    .line 64
    .line 65
    const/16 v0, 0x8

    .line 66
    .line 67
    aput-object p0, v3, v0

    .line 68
    .line 69
    iget-object p0, v4, Lkao;->A:Lqhw;

    .line 70
    .line 71
    invoke-interface {p0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    return-void
.end method
