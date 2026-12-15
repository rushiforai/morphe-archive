.class public final synthetic Lfsh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 1
    iput p3, p0, Lfsh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfsh;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput p2, p0, Lfsh;->a:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lfsh;->$cid:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    iget v0, p0, Lfsh;->a:I

    .line 12
    .line 13
    iget-object p0, p0, Lfsh;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lpaq;

    .line 16
    .line 17
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 18
    .line 19
    invoke-interface {p0, v0}, Lpac;->gu(I)Ljava/lang/CharSequence;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_3

    .line 24
    :cond_0
    iget-object v0, p0, Lfsh;->b:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Llut;

    .line 27
    .line 28
    iget-object v0, v0, Llut;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v0, Landroidx/work/impl/WorkDatabase;

    .line 31
    .line 32
    invoke-virtual {v0}, Landroidx/work/impl/WorkDatabase;->A()Ldar;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    const-string v4, "next_job_scheduler_id"

    .line 37
    .line 38
    invoke-interface {v3, v4}, Ldar;->a(Ljava/lang/String;)Ljava/lang/Long;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    const/4 v4, 0x0

    .line 43
    if-eqz v3, :cond_1

    .line 44
    .line 45
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 46
    .line 47
    .line 48
    move-result-wide v5

    .line 49
    long-to-int v3, v5

    .line 50
    goto :goto_0

    .line 51
    :cond_1
    move v3, v4

    .line 52
    :goto_0
    if-ne v3, v1, :cond_2

    .line 53
    .line 54
    move v1, v4

    .line 55
    goto :goto_1

    .line 56
    :cond_2
    add-int/lit8 v1, v3, 0x1

    .line 57
    .line 58
    :goto_1
    invoke-static {v0, v1}, Ldtk;->gB(Landroidx/work/impl/WorkDatabase;I)V

    .line 59
    .line 60
    .line 61
    if-ltz v3, :cond_3

    .line 62
    .line 63
    iget p0, p0, Lfsh;->a:I

    .line 64
    .line 65
    if-gt v3, p0, :cond_3

    .line 66
    .line 67
    move v4, v3

    .line 68
    goto :goto_2

    .line 69
    :cond_3
    invoke-static {v0, v2}, Ldtk;->gB(Landroidx/work/impl/WorkDatabase;I)V

    .line 70
    .line 71
    .line 72
    :goto_2
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    goto :goto_3

    .line 77
    :cond_4
    iget-object v0, p0, Lfsh;->b:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v0, Lfsl;

    .line 80
    .line 81
    iget-object v2, v0, Lfsl;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 82
    .line 83
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eq v3, v1, :cond_5

    .line 88
    .line 89
    iget p0, p0, Lfsh;->a:I

    .line 90
    .line 91
    invoke-virtual {v2, p0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndAdd(I)I

    .line 92
    .line 93
    .line 94
    :cond_5
    iget-boolean p0, v0, Lfsl;->e:Z

    .line 95
    .line 96
    if-nez p0, :cond_6

    .line 97
    .line 98
    invoke-virtual {v0}, Lfsl;->h()V

    .line 99
    .line 100
    .line 101
    :cond_6
    const/4 p0, 0x0

    .line 102
    :goto_3
    return-object p0
.end method
