.class public final Laeho;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Iterator;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field private b:I


# direct methods
.method public constructor <init>(Laehq;I)V
    .locals 0

    .line 1
    iput p2, p0, Laeho;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Laeho;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 p1, -0x1

    .line 9
    iput p1, p0, Laeho;->b:I

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lccf;I)V
    .locals 0

    .line 12
    iput p2, p0, Laeho;->$cid:I

    iput-object p1, p0, Laeho;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 p1, 0x0

    iput p1, p0, Laeho;->b:I

    return-void
.end method


# virtual methods
.method public final hasNext()Z
    .locals 4

    .line 1
    iget v0, p0, Laeho;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Laeho;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast v1, Lccf;

    .line 10
    .line 11
    iget-object v0, v1, Lccf;->b:Landroid/view/MotionEvent;

    .line 12
    .line 13
    iget p0, p0, Laeho;->b:I

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getHistorySize()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    add-int/2addr v0, v3

    .line 20
    if-ge p0, v0, :cond_1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    check-cast v1, Laehq;

    .line 24
    .line 25
    invoke-virtual {v1}, Laehq;->c()V

    .line 26
    .line 27
    .line 28
    iget p0, p0, Laeho;->b:I

    .line 29
    .line 30
    add-int/2addr p0, v3

    .line 31
    iget v0, v1, Laehq;->b:I

    .line 32
    .line 33
    if-ge p0, v0, :cond_1

    .line 34
    .line 35
    :goto_0
    move v2, v3

    .line 36
    :cond_1
    return v2
.end method

.method public final synthetic next()Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Laeho;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget v0, p0, Laeho;->b:I

    .line 6
    .line 7
    iget-object v1, p0, Laeho;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast v1, Lccf;

    .line 10
    .line 11
    iget-object v2, v1, Lccf;->b:Landroid/view/MotionEvent;

    .line 12
    .line 13
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getHistorySize()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-le v0, v3, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x0

    .line 20
    goto :goto_3

    .line 21
    :cond_0
    iget v0, v1, Lccf;->a:I

    .line 22
    .line 23
    new-instance v1, Ladvy;

    .line 24
    .line 25
    invoke-direct {v1, v0}, Ladvy;-><init>(I)V

    .line 26
    .line 27
    .line 28
    iget v3, p0, Laeho;->b:I

    .line 29
    .line 30
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getHistorySize()I

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    const/4 v5, 0x0

    .line 35
    if-ge v3, v4, :cond_2

    .line 36
    .line 37
    :goto_0
    iget v3, p0, Laeho;->b:I

    .line 38
    .line 39
    if-ge v5, v0, :cond_1

    .line 40
    .line 41
    iget-object v4, v1, Ladvy;->b:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v4, [Landroid/view/MotionEvent$PointerCoords;

    .line 44
    .line 45
    aget-object v4, v4, v5

    .line 46
    .line 47
    invoke-virtual {v2, v5, v3, v4}, Landroid/view/MotionEvent;->getHistoricalPointerCoords(IILandroid/view/MotionEvent$PointerCoords;)V

    .line 48
    .line 49
    .line 50
    add-int/lit8 v5, v5, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    invoke-virtual {v2, v3}, Landroid/view/MotionEvent;->getHistoricalEventTime(I)J

    .line 54
    .line 55
    .line 56
    move-result-wide v2

    .line 57
    iput-wide v2, v1, Ladvy;->a:J

    .line 58
    .line 59
    goto :goto_2

    .line 60
    :cond_2
    :goto_1
    if-ge v5, v0, :cond_3

    .line 61
    .line 62
    iget-object v3, v1, Ladvy;->b:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v3, [Landroid/view/MotionEvent$PointerCoords;

    .line 65
    .line 66
    aget-object v3, v3, v5

    .line 67
    .line 68
    invoke-virtual {v2, v5, v3}, Landroid/view/MotionEvent;->getPointerCoords(ILandroid/view/MotionEvent$PointerCoords;)V

    .line 69
    .line 70
    .line 71
    add-int/lit8 v5, v5, 0x1

    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_3
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getEventTime()J

    .line 75
    .line 76
    .line 77
    move-result-wide v2

    .line 78
    iput-wide v2, v1, Ladvy;->a:J

    .line 79
    .line 80
    :goto_2
    iget v0, p0, Laeho;->b:I

    .line 81
    .line 82
    add-int/lit8 v0, v0, 0x1

    .line 83
    .line 84
    iput v0, p0, Laeho;->b:I

    .line 85
    .line 86
    move-object p0, v1

    .line 87
    goto :goto_3

    .line 88
    :cond_4
    iget-object v0, p0, Laeho;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast v0, Laehq;

    .line 91
    .line 92
    invoke-virtual {v0}, Laehq;->c()V

    .line 93
    .line 94
    .line 95
    iget v1, p0, Laeho;->b:I

    .line 96
    .line 97
    add-int/lit8 v1, v1, 0x1

    .line 98
    .line 99
    iget v2, v0, Laehq;->b:I

    .line 100
    .line 101
    if-ge v1, v2, :cond_5

    .line 102
    .line 103
    iput v1, p0, Laeho;->b:I

    .line 104
    .line 105
    iget-object p0, v0, Laehq;->a:[Ljava/lang/Object;

    .line 106
    .line 107
    aget-object p0, p0, v1

    .line 108
    .line 109
    check-cast p0, Laehn;

    .line 110
    .line 111
    :goto_3
    return-object p0

    .line 112
    :cond_5
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 113
    .line 114
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 115
    .line 116
    .line 117
    throw p0
.end method
