.class final Lopt;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:J

.field final synthetic c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

.field final synthetic d:I

.field final synthetic e:I

.field final synthetic f:J


# direct methods
.method public constructor <init>(JLcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJLacvx;)V
    .locals 0

    .line 1
    iput-wide p1, p0, Lopt;->b:J

    .line 2
    .line 3
    iput-object p3, p0, Lopt;->c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 4
    .line 5
    iput p4, p0, Lopt;->d:I

    .line 6
    .line 7
    iput p5, p0, Lopt;->e:I

    .line 8
    .line 9
    iput-wide p6, p0, Lopt;->f:J

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p8}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lopt;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lopt;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lopt;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-wide v1, p0, Lopt;->b:J

    .line 11
    .line 12
    const/4 p1, 0x1

    .line 13
    iput p1, p0, Lopt;->a:I

    .line 14
    .line 15
    invoke-static {v1, v2, p0}, Lacyo;->aU(JLacvx;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    if-eq p1, v0, :cond_3

    .line 20
    .line 21
    :cond_0
    iget-object v1, p0, Lopt;->c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    iput-object p1, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->k:Ladds;

    .line 25
    .line 26
    iput-object p1, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->j:Ladba;

    .line 27
    .line 28
    iget-object v0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->d:Lopy;

    .line 29
    .line 30
    instance-of v2, v0, Lopu;

    .line 31
    .line 32
    if-eqz v2, :cond_1

    .line 33
    .line 34
    move-object p1, v0

    .line 35
    check-cast p1, Lopu;

    .line 36
    .line 37
    :cond_1
    if-eqz p1, :cond_2

    .line 38
    .line 39
    iget-boolean v0, p1, Lopu;->d:Z

    .line 40
    .line 41
    if-nez v0, :cond_2

    .line 42
    .line 43
    iget-object p1, p1, Lopu;->g:Landroid/graphics/PointF;

    .line 44
    .line 45
    if-nez p1, :cond_2

    .line 46
    .line 47
    iget v2, p0, Lopt;->d:I

    .line 48
    .line 49
    iget v3, p0, Lopt;->e:I

    .line 50
    .line 51
    iget-wide v4, p0, Lopt;->f:J

    .line 52
    .line 53
    new-instance v0, Lopw;

    .line 54
    .line 55
    invoke-direct/range {v0 .. v5}, Lopw;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJ)V

    .line 56
    .line 57
    .line 58
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->d:Lopy;

    .line 59
    .line 60
    sget-object v0, Lactx;->a:Lactx;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    sget-object v0, Lactx;->a:Lactx;

    .line 64
    .line 65
    :cond_3
    :goto_0
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 9

    .line 1
    new-instance v0, Lopt;

    .line 2
    .line 3
    iget-wide v1, p0, Lopt;->b:J

    .line 4
    .line 5
    iget-object v3, p0, Lopt;->c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 6
    .line 7
    iget v4, p0, Lopt;->d:I

    .line 8
    .line 9
    iget v5, p0, Lopt;->e:I

    .line 10
    .line 11
    iget-wide v6, p0, Lopt;->f:J

    .line 12
    .line 13
    move-object v8, p2

    .line 14
    invoke-direct/range {v0 .. v8}, Lopt;-><init>(JLcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJLacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
