.class public final Lfkz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqhw;

.field public c:Lflb;

.field public d:Lj$/time/Instant;

.field public e:Z

.field public f:Lj$/time/Duration;

.field private g:Lj$/time/Instant;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/metrics/JetsonSessionLogger"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfkz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfkz;->b:Lqhw;

    .line 5
    .line 6
    return-void
.end method

.method public static a(Z)Lxwq;
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    sget-object p0, Lxwq;->p:Lxwq;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    sget-object p0, Lxwq;->o:Lxwq;

    .line 7
    .line 8
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final b()Lj$/time/Duration;
    .locals 1

    .line 1
    iget-object p0, p0, Lfkz;->d:Lj$/time/Instant;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p0, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final c()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfkz;->c:Lflb;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput-boolean v1, p0, Lfkz;->e:Z

    .line 6
    .line 7
    iput-object v0, p0, Lfkz;->g:Lj$/time/Instant;

    .line 8
    .line 9
    iput-object v0, p0, Lfkz;->d:Lj$/time/Instant;

    .line 10
    .line 11
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfkz;->c:Lflb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lflb;->g()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lfkz;->c()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfkz;->c:Lflb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lflb;->b()V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Lfkz;->c()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfkz;->g:Lj$/time/Instant;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-object v1, p0, Lfkz;->g:Lj$/time/Instant;

    .line 7
    .line 8
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-static {v0, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iput-object v0, p0, Lfkz;->f:Lj$/time/Duration;

    .line 17
    .line 18
    iget-object p0, p0, Lfkz;->c:Lflb;

    .line 19
    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Lflb;->e(Lj$/time/Duration;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final g(Lj$/time/Duration;Labib;ZLxsb;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lfkz;->f()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfkz;->c:Lflb;

    .line 5
    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget-object p2, p2, Labib;->j:Labia;

    .line 9
    .line 10
    if-nez p2, :cond_0

    .line 11
    .line 12
    sget-object p2, Labia;->a:Labia;

    .line 13
    .line 14
    :cond_0
    iget p2, p2, Labia;->c:I

    .line 15
    .line 16
    invoke-static {p2}, Labju;->b(I)Labju;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    if-nez p2, :cond_1

    .line 21
    .line 22
    sget-object p2, Labju;->h:Labju;

    .line 23
    .line 24
    :cond_1
    const/4 v1, 0x2

    .line 25
    invoke-static {p3}, Lfkz;->a(Z)Lxwq;

    .line 26
    .line 27
    .line 28
    move-result-object p3

    .line 29
    invoke-virtual {v0, v1, p1, p3}, Lflb;->h(ILj$/time/Duration;Lxwq;)Z

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    if-eqz p1, :cond_2

    .line 34
    .line 35
    iget-object p1, v0, Lflb;->j:Laawz;

    .line 36
    .line 37
    invoke-virtual {p1}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast p3, Lxsf;

    .line 43
    .line 44
    sget-object v0, Lxsf;->a:Lxsf;

    .line 45
    .line 46
    invoke-virtual {p2}, Labju;->a()I

    .line 47
    .line 48
    .line 49
    move-result p2

    .line 50
    iput p2, p3, Lxsf;->h:I

    .line 51
    .line 52
    iget p2, p3, Lxsf;->b:I

    .line 53
    .line 54
    or-int/lit8 p2, p2, 0x20

    .line 55
    .line 56
    iput p2, p3, Lxsf;->b:I

    .line 57
    .line 58
    if-eqz p4, :cond_2

    .line 59
    .line 60
    invoke-virtual {p1}, Laawz;->O()V

    .line 61
    .line 62
    .line 63
    iget-object p1, p1, Laawz;->b:Laaxe;

    .line 64
    .line 65
    check-cast p1, Lxsf;

    .line 66
    .line 67
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    iput-object p4, p1, Lxsf;->i:Lxsb;

    .line 71
    .line 72
    iget p2, p1, Lxsf;->b:I

    .line 73
    .line 74
    or-int/lit8 p2, p2, 0x40

    .line 75
    .line 76
    iput p2, p1, Lxsf;->b:I

    .line 77
    .line 78
    :cond_2
    invoke-virtual {p0}, Lfkz;->d()V

    .line 79
    .line 80
    .line 81
    :cond_3
    return-void
.end method

.method public final h(Z)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lfkz;->j(Z)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    iput-boolean p1, p0, Lfkz;->e:Z

    .line 6
    .line 7
    return-void
.end method

.method public final i(Lflb;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfkz;->e:Z

    .line 3
    .line 4
    iget-object v0, p0, Lfkz;->c:Lflb;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0}, Lflb;->b()V

    .line 9
    .line 10
    .line 11
    :cond_0
    iput-object p1, p0, Lfkz;->c:Lflb;

    .line 12
    .line 13
    return-void
.end method

.method public final j(Z)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfkz;->d:Lj$/time/Instant;

    .line 3
    .line 4
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    iput-object v1, p0, Lfkz;->g:Lj$/time/Instant;

    .line 9
    .line 10
    iput-object v0, p0, Lfkz;->f:Lj$/time/Duration;

    .line 11
    .line 12
    invoke-static {p1}, Lfkz;->a(Z)Lxwq;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    new-instance v0, Lflb;

    .line 17
    .line 18
    iget-object v1, p0, Lfkz;->b:Lqhw;

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    const/4 v3, 0x2

    .line 22
    invoke-direct {v0, v1, v3, v2}, Lflb;-><init>(Lqhw;II)V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Lflb;->j:Laawz;

    .line 26
    .line 27
    invoke-virtual {v1}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v1, Lxsf;

    .line 33
    .line 34
    sget-object v2, Lxsf;->a:Lxsf;

    .line 35
    .line 36
    iget p1, p1, Lxwq;->q:I

    .line 37
    .line 38
    iput p1, v1, Lxsf;->d:I

    .line 39
    .line 40
    iget p1, v1, Lxsf;->b:I

    .line 41
    .line 42
    or-int/2addr p1, v3

    .line 43
    iput p1, v1, Lxsf;->b:I

    .line 44
    .line 45
    invoke-virtual {p0, v0}, Lfkz;->i(Lflb;)V

    .line 46
    .line 47
    .line 48
    return-void
.end method
