.class public final Lwle;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/util/List;

.field public b:F

.field public c:F

.field public d:F

.field public e:F

.field public f:F

.field public g:F

.field public h:F

.field public i:F

.field public j:Lbaw;

.field public k:F

.field public l:F

.field public m:Lvbh;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 57
    new-instance v0, Lwjx;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Lwjx;-><init>([B)V

    invoke-direct {p0, v0}, Lwle;-><init>(Lwjx;)V

    return-void
.end method

.method public constructor <init>(Lwjx;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lwjx;->a:Ljava/util/List;

    .line 5
    .line 6
    iput-object v0, p0, Lwle;->a:Ljava/util/List;

    .line 7
    .line 8
    iget v0, p1, Lwjx;->b:F

    .line 9
    .line 10
    iput v0, p0, Lwle;->b:F

    .line 11
    .line 12
    iget v0, p1, Lwjx;->c:F

    .line 13
    .line 14
    iput v0, p0, Lwle;->c:F

    .line 15
    .line 16
    iget-object v0, p1, Lwjx;->m:Lvbh;

    .line 17
    .line 18
    iput-object v0, p0, Lwle;->m:Lvbh;

    .line 19
    .line 20
    iget v0, p1, Lwjx;->d:F

    .line 21
    .line 22
    iput v0, p0, Lwle;->d:F

    .line 23
    .line 24
    iget v0, p1, Lwjx;->e:F

    .line 25
    .line 26
    iput v0, p0, Lwle;->e:F

    .line 27
    .line 28
    iget v0, p1, Lwjx;->f:F

    .line 29
    .line 30
    iput v0, p0, Lwle;->f:F

    .line 31
    .line 32
    iget v0, p1, Lwjx;->g:F

    .line 33
    .line 34
    iput v0, p0, Lwle;->g:F

    .line 35
    .line 36
    iget v0, p1, Lwjx;->h:F

    .line 37
    .line 38
    iput v0, p0, Lwle;->h:F

    .line 39
    .line 40
    iget v0, p1, Lwjx;->i:F

    .line 41
    .line 42
    iput v0, p0, Lwle;->i:F

    .line 43
    .line 44
    iget-object v0, p1, Lwjx;->j:Lbaw;

    .line 45
    .line 46
    iput-object v0, p0, Lwle;->j:Lbaw;

    .line 47
    .line 48
    iget v0, p1, Lwjx;->k:F

    .line 49
    .line 50
    iput v0, p0, Lwle;->k:F

    .line 51
    .line 52
    iget p1, p1, Lwjx;->l:F

    .line 53
    .line 54
    iput p1, p0, Lwle;->l:F

    .line 55
    .line 56
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    sget-object v0, Lwkc;->a:Ljava/lang/String;

    .line 2
    .line 3
    new-instance v1, Lwkc;

    .line 4
    .line 5
    invoke-direct {v1, v0}, Lwkc;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-static {v1}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lwle;->a:Ljava/util/List;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput v0, p0, Lwle;->b:F

    .line 16
    .line 17
    iput v0, p0, Lwle;->h:F

    .line 18
    .line 19
    iput v0, p0, Lwle;->d:F

    .line 20
    .line 21
    iput v0, p0, Lwle;->l:F

    .line 22
    .line 23
    return-void
.end method
