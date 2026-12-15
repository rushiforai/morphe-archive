.class public final Lsey;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lxwj;

.field public b:Ljava/lang/Integer;

.field public c:Lojj;

.field public d:Ljava/lang/Integer;

.field public e:Lsed;

.field public f:B

.field public g:I

.field private h:Ljava/lang/Integer;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a(Lxwj;)Lsey;
    .locals 1

    .line 1
    new-instance v0, Lsey;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p0, v0, Lsey;->a:Lxwj;

    .line 7
    .line 8
    iget-byte p0, v0, Lsey;->f:B

    .line 9
    .line 10
    or-int/lit8 p0, p0, 0x1

    .line 11
    .line 12
    int-to-byte p0, p0

    .line 13
    iput-byte p0, v0, Lsey;->f:B

    .line 14
    .line 15
    return-object v0
.end method


# virtual methods
.method public final b()Lsea;
    .locals 10

    .line 1
    iget-byte v0, p0, Lsey;->f:B

    .line 2
    .line 3
    not-int v0, v0

    .line 4
    and-int/lit8 v1, v0, 0x1

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    iget-object v2, p0, Lsey;->a:Lxwj;

    .line 9
    .line 10
    iget-object v3, p0, Lsey;->b:Ljava/lang/Integer;

    .line 11
    .line 12
    iget v4, p0, Lsey;->g:I

    .line 13
    .line 14
    iget-object v5, p0, Lsey;->c:Lojj;

    .line 15
    .line 16
    iget-object v6, p0, Lsey;->d:Ljava/lang/Integer;

    .line 17
    .line 18
    iget-object v7, p0, Lsey;->e:Lsed;

    .line 19
    .line 20
    iget-object v8, p0, Lsey;->h:Ljava/lang/Integer;

    .line 21
    .line 22
    and-int/lit16 v9, v0, 0xfe

    .line 23
    .line 24
    new-instance v1, Lsea;

    .line 25
    .line 26
    invoke-direct/range {v1 .. v9}, Lsea;-><init>(Lxwj;Ljava/lang/Integer;ILojj;Ljava/lang/Integer;Lsed;Ljava/lang/Integer;I)V

    .line 27
    .line 28
    .line 29
    return-object v1

    .line 30
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 31
    .line 32
    const-string v0, "Missing required properties: source"

    .line 33
    .line 34
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    throw p0
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-byte v0, p0, Lsey;->f:B

    .line 2
    .line 3
    or-int/lit8 v0, v0, -0x80

    .line 4
    .line 5
    int-to-byte v0, v0

    .line 6
    iput-byte v0, p0, Lsey;->f:B

    .line 7
    .line 8
    return-void
.end method

.method public final d(Ljava/lang/Integer;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lsey;->h:Ljava/lang/Integer;

    .line 2
    .line 3
    iget-byte p1, p0, Lsey;->f:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lsey;->f:B

    .line 9
    .line 10
    return-void
.end method
