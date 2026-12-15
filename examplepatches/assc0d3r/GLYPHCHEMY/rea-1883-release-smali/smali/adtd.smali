.class public final Ladtd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;


# instance fields
.field public final a:Ladsz;

.field public final b:Ladsx;

.field public final c:Ljava/lang/String;

.field public final d:I

.field public final e:Ladsp;

.field public final f:Ladsq;

.field public final g:Ladtf;

.field public final h:Laean;

.field public final i:Ladtd;

.field public final j:Ladtd;

.field public final k:Ladtd;

.field public final l:J

.field public final m:J

.field public final n:Laduo;

.field public final o:Ladti;

.field public final p:Z

.field private q:Ladry;


# direct methods
.method public constructor <init>(Ladsz;Ladsx;Ljava/lang/String;ILadsp;Ladsq;Ladtf;Laean;Ladtd;Ladtd;Ladtd;JJLaduo;Ladti;)V
    .locals 2

    move-object/from16 v0, p17

    if-nez p7, :cond_0

    .line 1
    const-string v1, "body"

    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    if-nez v0, :cond_1

    const-string v1, "trailersSource"

    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    :cond_1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ladtd;->a:Ladsz;

    iput-object p2, p0, Ladtd;->b:Ladsx;

    iput-object p3, p0, Ladtd;->c:Ljava/lang/String;

    iput p4, p0, Ladtd;->d:I

    iput-object p5, p0, Ladtd;->e:Ladsp;

    iput-object p6, p0, Ladtd;->f:Ladsq;

    iput-object p7, p0, Ladtd;->g:Ladtf;

    iput-object p8, p0, Ladtd;->h:Laean;

    iput-object p9, p0, Ladtd;->i:Ladtd;

    iput-object p10, p0, Ladtd;->j:Ladtd;

    iput-object p11, p0, Ladtd;->k:Ladtd;

    iput-wide p12, p0, Ladtd;->l:J

    move-wide/from16 p1, p14

    iput-wide p1, p0, Ladtd;->m:J

    move-object/from16 p1, p16

    iput-object p1, p0, Ladtd;->n:Laduo;

    iput-object v0, p0, Ladtd;->o:Ladti;

    const/16 p1, 0xc8

    const/4 p2, 0x0

    if-lt p4, p1, :cond_2

    const/16 p1, 0x12c

    if-ge p4, p1, :cond_2

    const/4 p2, 0x1

    :cond_2
    iput-boolean p2, p0, Ladtd;->p:Z

    return-void
.end method


# virtual methods
.method public final a()Ladry;
    .locals 2

    .line 1
    iget-object v0, p0, Ladtd;->q:Ladry;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ladtd;->f:Ladsq;

    .line 6
    .line 7
    sget v1, Ladry;->n:I

    .line 8
    .line 9
    invoke-static {v0}, Laegz;->s(Ladsq;)Ladry;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Ladtd;->q:Ladry;

    .line 14
    .line 15
    :cond_0
    return-object v0
.end method

.method public final b(Ljava/lang/String;)Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ladtd;->f:Ladsq;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ladsq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    :cond_0
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Ladtd;->g:Ladtf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladtf;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "Response{protocol="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Ladtd;->b:Ladsx;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", code="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget v1, p0, Ladtd;->d:I

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", message="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Ladtd;->c:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, ", url="

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Ladtd;->a:Ladsz;

    .line 39
    .line 40
    iget-object p0, p0, Ladsz;->a:Ladss;

    .line 41
    .line 42
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    const/16 p0, 0x7d

    .line 46
    .line 47
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    return-object p0
.end method
