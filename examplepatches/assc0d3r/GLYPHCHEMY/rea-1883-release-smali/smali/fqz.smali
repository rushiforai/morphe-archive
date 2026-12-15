.class public final Lfqz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lfqz;

.field public static final b:Lfqz;

.field public static final c:Lfqz;


# instance fields
.field public final d:J

.field public e:Lj$/time/Instant;

.field public f:Ljava/lang/CharSequence;

.field public g:Lfrb;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lfqz;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Lfqz;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lfqz;->a:Lfqz;

    .line 8
    .line 9
    new-instance v0, Lfqz;

    .line 10
    .line 11
    const/4 v1, 0x2

    .line 12
    invoke-direct {v0, v1}, Lfqz;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lfqz;->b:Lfqz;

    .line 16
    .line 17
    new-instance v0, Lfqz;

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    invoke-direct {v0, v1}, Lfqz;-><init>(I)V

    .line 21
    .line 22
    .line 23
    sput-object v0, Lfqz;->c:Lfqz;

    .line 24
    .line 25
    return-void
.end method

.method private constructor <init>(I)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lfrb;->a()Lfra;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0, p1}, Lfra;->h(I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Lfra;->a()Lfrb;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lfqz;->g:Lfrb;

    .line 16
    .line 17
    const-wide/16 v0, -0x1

    .line 18
    .line 19
    iput-wide v0, p0, Lfqz;->d:J

    .line 20
    .line 21
    sget-object p1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 22
    .line 23
    iput-object p1, p0, Lfqz;->e:Lj$/time/Instant;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Lfqy;)V
    .locals 2

    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-wide v0, p1, Lfqy;->a:J

    iput-wide v0, p0, Lfqz;->d:J

    iget-object v0, p1, Lfqy;->c:Lfra;

    invoke-virtual {v0}, Lfra;->a()Lfrb;

    move-result-object v0

    iput-object v0, p0, Lfqz;->g:Lfrb;

    iget-object p1, p1, Lfqy;->b:Lj$/time/Instant;

    iput-object p1, p0, Lfqz;->e:Lj$/time/Instant;

    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->d:I

    .line 4
    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    goto :goto_0

    .line 10
    :pswitch_0
    const p0, 0x7f080548

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :pswitch_1
    const p0, 0x7f080546

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_2
    const p0, 0x7f080542

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_3
    const p0, 0x7f080541

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :pswitch_4
    const p0, 0x7f080545

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_5
    const p0, 0x7f080549

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_6
    const p0, 0x7f080543

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :pswitch_7
    const p0, 0x7f08054c

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_8
    const p0, 0x7f080573

    .line 43
    .line 44
    .line 45
    :goto_0
    return p0

    .line 46
    nop

    .line 47
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_3
        :pswitch_1
        :pswitch_0
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_3
        :pswitch_1
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->d:I

    .line 4
    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    goto :goto_0

    .line 10
    :pswitch_0
    const p0, 0x7f0804b8

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :pswitch_1
    const p0, 0x7f080547

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_2
    const p0, 0x7f0804cb

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_3
    const p0, 0x7f080494

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :pswitch_4
    const p0, 0x7f080473

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_5
    const p0, 0x7f08041d

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_6
    const p0, 0x7f080497

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :pswitch_7
    const p0, 0x7f080491

    .line 39
    .line 40
    .line 41
    :goto_0
    return p0

    .line 42
    nop

    .line 43
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_3
        :pswitch_1
        :pswitch_0
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_3
        :pswitch_1
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final c()I
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->d:I

    .line 4
    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    goto :goto_0

    .line 10
    :pswitch_0
    const p0, 0x7f140871

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :pswitch_1
    const p0, 0x7f140862

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_2
    const p0, 0x7f140726

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_3
    const p0, 0x7f14038c

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :pswitch_4
    const p0, 0x7f140228

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_5
    const p0, 0x7f140086

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_6
    const p0, 0x7f140277

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :pswitch_7
    const p0, 0x7f140275

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_8
    const p0, 0x7f140046

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :pswitch_9
    const p0, 0x7f14083f

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :pswitch_a
    const p0, 0x7f140884

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :pswitch_b
    const p0, 0x7f1402d0

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :pswitch_c
    const p0, 0x7f14143a

    .line 59
    .line 60
    .line 61
    :goto_0
    return p0

    .line 62
    nop

    .line 63
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final d()I
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->d:I

    .line 4
    .line 5
    return p0
.end method

.method public final e()I
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->c:I

    .line 4
    .line 5
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lfqz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lfqz;

    .line 6
    .line 7
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 8
    .line 9
    iget-object p1, p1, Lfqz;->g:Lfrb;

    .line 10
    .line 11
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method public final f()I
    .locals 2

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->c:I

    .line 4
    .line 5
    and-int/lit8 v0, p0, 0x4

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    if-ne v0, v1, :cond_0

    .line 9
    .line 10
    const p0, 0x7f1401a2

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    and-int/lit8 v0, p0, 0x8

    .line 15
    .line 16
    const/16 v1, 0x8

    .line 17
    .line 18
    if-ne v0, v1, :cond_1

    .line 19
    .line 20
    const p0, 0x7f1401a4

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    and-int/lit8 v0, p0, 0x10

    .line 25
    .line 26
    const/16 v1, 0x10

    .line 27
    .line 28
    if-ne v0, v1, :cond_2

    .line 29
    .line 30
    const p0, 0x7f1401a3

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_2
    const/16 v0, 0x20

    .line 35
    .line 36
    and-int/2addr p0, v0

    .line 37
    if-ne p0, v0, :cond_3

    .line 38
    .line 39
    const p0, 0x7f1401a5

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_3
    const/4 p0, 0x0

    .line 44
    :goto_0
    return p0
.end method

.method public final g()I
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->g:I

    .line 4
    .line 5
    return p0
.end method

.method public final h()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget-object p0, p0, Lfrb;->b:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    invoke-virtual {p0}, Lfrb;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final i()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget-object p0, p0, Lfrb;->a:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final j()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget-object p0, p0, Lfrb;->e:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final k(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget v1, v0, Lfrb;->c:I

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    or-int/lit8 v1, v1, 0x1

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    and-int/lit8 v1, v1, -0x2

    .line 11
    .line 12
    :goto_0
    new-instance p1, Lfra;

    .line 13
    .line 14
    invoke-direct {p1, v0}, Lfra;-><init>(Lfrb;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1, v1}, Lfra;->e(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p1}, Lfra;->a()Lfrb;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Lfqz;->g:Lfrb;

    .line 25
    .line 26
    return-void
.end method

.method public final l(Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    new-instance v1, Lfra;

    .line 4
    .line 5
    invoke-direct {v1, v0}, Lfra;-><init>(Lfrb;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v1, p1}, Lfra;->f(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v1}, Lfra;->a()Lfrb;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lfqz;->g:Lfrb;

    .line 16
    .line 17
    return-void
.end method

.method public final m()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget-boolean p0, p0, Lfrb;->h:Z

    .line 4
    .line 5
    return p0
.end method

.method public final n()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->c:I

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    and-int/2addr p0, v0

    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    :cond_0
    return v0
.end method

.method public final o()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lfqz;->g:Lfrb;

    .line 2
    .line 3
    iget p0, p0, Lfrb;->c:I

    .line 4
    .line 5
    const/4 v0, 0x2

    .line 6
    and-int/2addr p0, v0

    .line 7
    if-ne p0, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Lfqz;->e:Lj$/time/Instant;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lfqz;->g:Lfrb;

    .line 8
    .line 9
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    new-instance v2, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v3, "ClipItem{ id = "

    .line 16
    .line 17
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-wide v3, p0, Lfqz;->d:J

    .line 21
    .line 22
    invoke-virtual {v2, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    const-string p0, ", timestamp = "

    .line 26
    .line 27
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string p0, ", clipItemContent = "

    .line 34
    .line 35
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    const/16 p0, 0x7d

    .line 42
    .line 43
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0
.end method
