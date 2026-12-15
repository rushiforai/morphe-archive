.class public final synthetic Llri;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgm;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J

.field public final synthetic b:J

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;JJI)V
    .locals 0

    .line 1
    iput p6, p0, Llri;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llri;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-wide p2, p0, Llri;->a:J

    .line 9
    .line 10
    iput-wide p4, p0, Llri;->b:J

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Lmgt;)V
    .locals 9

    .line 1
    iget v0, p0, Llri;->$cid:I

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
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 9
    .line 10
    .line 11
    move-result-wide v5

    .line 12
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 13
    .line 14
    .line 15
    move-result-wide v0

    .line 16
    iget-wide v2, p0, Llri;->a:J

    .line 17
    .line 18
    sub-long v7, v0, v2

    .line 19
    .line 20
    iget-object v0, p0, Llri;->c:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v0, Llrm;

    .line 23
    .line 24
    iget-object v0, v0, Llrm;->b:Llrf;

    .line 25
    .line 26
    const v1, 0x8aaf

    .line 27
    .line 28
    .line 29
    iget-wide v3, p0, Llri;->b:J

    .line 30
    .line 31
    move-object v2, p1

    .line 32
    invoke-virtual/range {v0 .. v8}, Llrf;->a(ILmgt;JJJ)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    move-object v2, p1

    .line 37
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 38
    .line 39
    .line 40
    move-result-wide v5

    .line 41
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 42
    .line 43
    .line 44
    move-result-wide v0

    .line 45
    iget-wide v3, p0, Llri;->a:J

    .line 46
    .line 47
    sub-long v7, v0, v3

    .line 48
    .line 49
    iget-object p1, p0, Llri;->c:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p1, Lmmr;

    .line 52
    .line 53
    iget-object p1, p1, Lmmr;->b:Ljava/lang/Object;

    .line 54
    .line 55
    iget-wide v3, p0, Llri;->b:J

    .line 56
    .line 57
    move-object v0, p1

    .line 58
    check-cast v0, Llrf;

    .line 59
    .line 60
    const v1, 0x8aad

    .line 61
    .line 62
    .line 63
    invoke-virtual/range {v0 .. v8}, Llrf;->a(ILmgt;JJJ)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_1
    move-object v2, p1

    .line 68
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 69
    .line 70
    .line 71
    move-result-wide v5

    .line 72
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 73
    .line 74
    .line 75
    move-result-wide v0

    .line 76
    iget-wide v3, p0, Llri;->a:J

    .line 77
    .line 78
    sub-long v7, v0, v3

    .line 79
    .line 80
    iget-object p1, p0, Llri;->c:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast p1, Lmmr;

    .line 83
    .line 84
    iget-object p1, p1, Lmmr;->b:Ljava/lang/Object;

    .line 85
    .line 86
    iget-wide v3, p0, Llri;->b:J

    .line 87
    .line 88
    move-object v0, p1

    .line 89
    check-cast v0, Llrf;

    .line 90
    .line 91
    const v1, 0x8aae

    .line 92
    .line 93
    .line 94
    invoke-virtual/range {v0 .. v8}, Llrf;->a(ILmgt;JJJ)V

    .line 95
    .line 96
    .line 97
    :goto_0
    return-void
.end method
