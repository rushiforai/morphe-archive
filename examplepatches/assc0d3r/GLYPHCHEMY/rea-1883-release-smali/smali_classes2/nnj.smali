.class public final synthetic Lnnj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/animation/AnimatorListenerAdapter;Ljava/lang/Runnable;I)V
    .locals 0

    .line 1
    iput p3, p0, Lnnj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnnj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnnj;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lmuc;Lmua;I)V
    .locals 0

    .line 11
    iput p3, p0, Lnnj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnnj;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnnj;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lbvz;ZFF)V
    .locals 0

    .line 1
    iget p1, p0, Lnnj;->$cid:I

    .line 2
    .line 3
    const/4 p3, 0x0

    .line 4
    if-eqz p1, :cond_2

    .line 5
    .line 6
    const/4 p4, 0x1

    .line 7
    if-eq p1, p4, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Lnnj;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p1, Lnnq;

    .line 12
    .line 13
    iget-object p1, p1, Lnnq;->e:Lnnr;

    .line 14
    .line 15
    iput-object p3, p1, Lnnr;->b:Lbwe;

    .line 16
    .line 17
    iget-object p0, p0, Lnnj;->b:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object p1, p0, Lnnj;->b:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p1, Lmuc;

    .line 26
    .line 27
    iput-object p3, p1, Lmuc;->g:Lbwe;

    .line 28
    .line 29
    const/high16 p4, 0x3f800000    # 1.0f

    .line 30
    .line 31
    invoke-virtual {p1, p4}, Lmuc;->a(F)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lnnj;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Lmua;

    .line 37
    .line 38
    iget-object p1, p0, Lmua;->d:Lrrg;

    .line 39
    .line 40
    iput-object p3, p1, Lrrg;->a:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object p3, p0, Lmua;->c:Ljava/lang/Runnable;

    .line 43
    .line 44
    iget-boolean p4, p0, Lmua;->b:Z

    .line 45
    .line 46
    if-eqz p4, :cond_1

    .line 47
    .line 48
    invoke-interface {p3}, Ljava/lang/Runnable;->run()V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    if-nez p2, :cond_3

    .line 53
    .line 54
    iget-object p0, p0, Lmua;->a:Lmvd;

    .line 55
    .line 56
    iget-object p1, p1, Lrrg;->b:Ljava/lang/Object;

    .line 57
    .line 58
    iget-object p0, p0, Lmvd;->b:Ljava/lang/String;

    .line 59
    .line 60
    invoke-interface {p1, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    invoke-interface {p3}, Ljava/lang/Runnable;->run()V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_2
    iget-object p1, p0, Lnnj;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p1, Lnnk;

    .line 70
    .line 71
    iget-object p1, p1, Lnnk;->d:Lnnn;

    .line 72
    .line 73
    iput-object p3, p1, Lnnn;->b:Lbwe;

    .line 74
    .line 75
    iget-object p0, p0, Lnnj;->b:Ljava/lang/Object;

    .line 76
    .line 77
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 78
    .line 79
    .line 80
    :cond_3
    :goto_0
    return-void
.end method
