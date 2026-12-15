.class abstract Ladyu;
.super Ladtb;
.source "PG"


# instance fields
.field c:Laeaq;

.field d:J

.field e:Ljava/io/OutputStream;

.field f:Z


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ladtb;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public b()J
    .locals 2

    .line 1
    iget-wide v0, p0, Ladyu;->d:J

    .line 2
    .line 3
    return-wide v0
.end method

.method public d(Ladsz;)Ladsz;
    .locals 0

    .line 1
    return-object p1
.end method

.method final e(Ladzh;J)V
    .locals 1

    .line 1
    invoke-interface {p1}, Ladzh;->jV()Laeaq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, Ladyu;->c:Laeaq;

    .line 6
    .line 7
    iput-wide p2, p0, Ladyu;->d:J

    .line 8
    .line 9
    new-instance v0, Ladyt;

    .line 10
    .line 11
    invoke-direct {v0, p0, p2, p3, p1}, Ladyt;-><init>(Ladyu;JLadzh;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Ladyu;->e:Ljava/io/OutputStream;

    .line 15
    .line 16
    return-void
.end method
