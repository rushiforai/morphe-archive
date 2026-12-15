.class public final synthetic Lmiq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgo;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;JI)V
    .locals 0

    .line 1
    iput p4, p0, Lmiq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmiq;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-wide p2, p0, Lmiq;->a:J

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final d(Ljava/lang/Exception;)V
    .locals 3

    .line 1
    iget v0, p0, Lmiq;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-wide v1, p0, Lmiq;->a:J

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    if-eq v0, p1, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lmiq;->b:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Laaqe;

    .line 13
    .line 14
    iget-object p0, p0, Laaqe;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 17
    .line 18
    invoke-virtual {p0, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object p0, p0, Lmiq;->b:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Llxg;

    .line 25
    .line 26
    iget-object p0, p0, Llxg;->b:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 29
    .line 30
    invoke-virtual {p0, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    instance-of v0, p1, Lljf;

    .line 35
    .line 36
    if-eqz v0, :cond_2

    .line 37
    .line 38
    check-cast p1, Lljf;

    .line 39
    .line 40
    iget-object p1, p1, Lljf;->a:Lcom/google/android/gms/common/api/Status;

    .line 41
    .line 42
    iget-object p1, p1, Lcom/google/android/gms/common/api/Status;->i:Llhx;

    .line 43
    .line 44
    if-eqz p1, :cond_2

    .line 45
    .line 46
    iget p1, p1, Llhx;->c:I

    .line 47
    .line 48
    const/16 v0, 0x18

    .line 49
    .line 50
    if-ne p1, v0, :cond_2

    .line 51
    .line 52
    iget-wide v0, p0, Lmiq;->a:J

    .line 53
    .line 54
    iget-object p0, p0, Lmiq;->b:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Lnyp;

    .line 57
    .line 58
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 61
    .line 62
    invoke-virtual {p0, v0, v1}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 63
    .line 64
    .line 65
    :cond_2
    :goto_0
    return-void
.end method
