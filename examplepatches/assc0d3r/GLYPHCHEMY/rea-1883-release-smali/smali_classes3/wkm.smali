.class public final Lwkm;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:F

.field public b:F

.field public c:F

.field public d:F

.field public e:F

.field public f:F

.field public g:F

.field public h:F

.field public i:I

.field public j:F

.field public k:F

.field private l:Ljava/lang/String;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 53
    const/4 v0, 0x0

    invoke-direct {p0, v0}, Lwkm;-><init>([B)V

    return-void
.end method

.method public constructor <init>(Lwjj;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lwjj;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object v0, p0, Lwkm;->l:Ljava/lang/String;

    .line 7
    .line 8
    iget v0, p1, Lwjj;->b:F

    .line 9
    .line 10
    iput v0, p0, Lwkm;->a:F

    .line 11
    .line 12
    iget v0, p1, Lwjj;->c:F

    .line 13
    .line 14
    iput v0, p0, Lwkm;->b:F

    .line 15
    .line 16
    iget v0, p1, Lwjj;->d:F

    .line 17
    .line 18
    iput v0, p0, Lwkm;->c:F

    .line 19
    .line 20
    iget v0, p1, Lwjj;->e:F

    .line 21
    .line 22
    iput v0, p0, Lwkm;->d:F

    .line 23
    .line 24
    iget v0, p1, Lwjj;->f:F

    .line 25
    .line 26
    iput v0, p0, Lwkm;->e:F

    .line 27
    .line 28
    iget v0, p1, Lwjj;->g:F

    .line 29
    .line 30
    iput v0, p0, Lwkm;->f:F

    .line 31
    .line 32
    iget v0, p1, Lwjj;->h:F

    .line 33
    .line 34
    iput v0, p0, Lwkm;->g:F

    .line 35
    .line 36
    iget v0, p1, Lwjj;->i:F

    .line 37
    .line 38
    iput v0, p0, Lwkm;->h:F

    .line 39
    .line 40
    iget v0, p1, Lwjj;->j:I

    .line 41
    .line 42
    iput v0, p0, Lwkm;->i:I

    .line 43
    .line 44
    iget v0, p1, Lwjj;->k:F

    .line 45
    .line 46
    iput v0, p0, Lwkm;->j:F

    .line 47
    .line 48
    iget p1, p1, Lwjj;->l:F

    .line 49
    .line 50
    iput p1, p0, Lwkm;->k:F

    .line 51
    .line 52
    return-void
.end method

.method public synthetic constructor <init>([B)V
    .locals 1

    .line 54
    new-instance p1, Lwjj;

    const/4 v0, 0x0

    invoke-direct {p1, v0}, Lwjj;-><init>([B)V

    invoke-direct {p0, p1}, Lwkm;-><init>(Lwjj;)V

    return-void
.end method

.method static synthetic b(Lwkv;)Lactx;
    .locals 1

    .line 1
    const-string v0, "$this$copy"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lwkv;->a:F

    .line 8
    .line 9
    const/high16 v0, 0x3f800000    # 1.0f

    .line 10
    .line 11
    iput v0, p0, Lwkv;->g:F

    .line 12
    .line 13
    sget-object p0, Lactx;->a:Lactx;

    .line 14
    .line 15
    return-object p0
.end method

.method static synthetic c(Lwli;)Lactx;
    .locals 1

    .line 1
    const-string v0, "$this$copy"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lwli;->c:F

    .line 8
    .line 9
    const/high16 v0, 0x3f800000    # 1.0f

    .line 10
    .line 11
    iput v0, p0, Lwli;->d:F

    .line 12
    .line 13
    sget-object p0, Lactx;->a:Lactx;

    .line 14
    .line 15
    return-object p0
.end method

.method static synthetic d(Lwkm;)Lactx;
    .locals 1

    .line 1
    const-string v0, "$this$copy"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lwkm;->j:F

    .line 8
    .line 9
    const/high16 v0, 0x3f800000    # 1.0f

    .line 10
    .line 11
    iput v0, p0, Lwkm;->k:F

    .line 12
    .line 13
    sget-object p0, Lactx;->a:Lactx;

    .line 14
    .line 15
    return-object p0
.end method

.method public static synthetic e(Lwkl;)Lactx;
    .locals 2

    .line 1
    const-string v0, "$this$transition"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-wide/16 v0, 0x4b0

    .line 7
    .line 8
    iput-wide v0, p0, Lwkj;->a:J

    .line 9
    .line 10
    sget-object p0, Lactx;->a:Lactx;

    .line 11
    .line 12
    return-object p0
.end method

.method static synthetic f(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    check-cast p0, Lwlb;

    .line 2
    .line 3
    const-string v0, "$this$copy"

    .line 4
    .line 5
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lwlb;->a()V

    .line 9
    .line 10
    .line 11
    sget-object p0, Lactx;->a:Lactx;

    .line 12
    .line 13
    return-object p0
.end method


# virtual methods
.method public final a()Lwjj;
    .locals 13

    .line 1
    new-instance v0, Lwjj;

    .line 2
    .line 3
    iget-object v1, p0, Lwkm;->l:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Lwkm;->a:F

    .line 6
    .line 7
    iget v3, p0, Lwkm;->b:F

    .line 8
    .line 9
    iget v4, p0, Lwkm;->c:F

    .line 10
    .line 11
    iget v5, p0, Lwkm;->d:F

    .line 12
    .line 13
    iget v6, p0, Lwkm;->e:F

    .line 14
    .line 15
    iget v7, p0, Lwkm;->f:F

    .line 16
    .line 17
    iget v8, p0, Lwkm;->g:F

    .line 18
    .line 19
    iget v9, p0, Lwkm;->h:F

    .line 20
    .line 21
    iget v10, p0, Lwkm;->i:I

    .line 22
    .line 23
    iget v11, p0, Lwkm;->j:F

    .line 24
    .line 25
    iget v12, p0, Lwkm;->k:F

    .line 26
    .line 27
    invoke-direct/range {v0 .. v12}, Lwjj;-><init>(Ljava/lang/String;FFFFFFFFIFF)V

    .line 28
    .line 29
    .line 30
    return-object v0
.end method
