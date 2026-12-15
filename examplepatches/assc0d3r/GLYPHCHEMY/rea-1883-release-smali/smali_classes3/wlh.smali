.class public final Lwlh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:F

.field public b:F

.field public c:F

.field public d:F

.field public e:F

.field public f:F

.field public g:I

.field public h:F


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 37
    const/4 v0, 0x0

    invoke-direct {p0, v0}, Lwlh;-><init>([B)V

    return-void
.end method

.method public constructor <init>(Lwkb;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget v0, p1, Lwkb;->a:F

    .line 5
    .line 6
    iput v0, p0, Lwlh;->a:F

    .line 7
    .line 8
    iget v0, p1, Lwkb;->b:F

    .line 9
    .line 10
    iput v0, p0, Lwlh;->b:F

    .line 11
    .line 12
    iget v0, p1, Lwkb;->c:F

    .line 13
    .line 14
    iput v0, p0, Lwlh;->c:F

    .line 15
    .line 16
    iget v0, p1, Lwkb;->d:F

    .line 17
    .line 18
    iput v0, p0, Lwlh;->d:F

    .line 19
    .line 20
    iget v0, p1, Lwkb;->e:F

    .line 21
    .line 22
    iput v0, p0, Lwlh;->e:F

    .line 23
    .line 24
    iget v0, p1, Lwkb;->f:F

    .line 25
    .line 26
    iput v0, p0, Lwlh;->f:F

    .line 27
    .line 28
    iget v0, p1, Lwkb;->g:I

    .line 29
    .line 30
    iput v0, p0, Lwlh;->g:I

    .line 31
    .line 32
    iget p1, p1, Lwkb;->h:F

    .line 33
    .line 34
    iput p1, p0, Lwlh;->h:F

    .line 35
    .line 36
    return-void
.end method

.method public synthetic constructor <init>([B)V
    .locals 1

    .line 38
    new-instance p1, Lwkb;

    const/4 v0, 0x0

    invoke-direct {p1, v0}, Lwkb;-><init>([B)V

    invoke-direct {p0, p1}, Lwlh;-><init>(Lwkb;)V

    return-void
.end method


# virtual methods
.method public final a()Lwkb;
    .locals 9

    .line 1
    new-instance v0, Lwkb;

    .line 2
    .line 3
    iget v1, p0, Lwlh;->a:F

    .line 4
    .line 5
    iget v2, p0, Lwlh;->b:F

    .line 6
    .line 7
    iget v3, p0, Lwlh;->c:F

    .line 8
    .line 9
    iget v4, p0, Lwlh;->d:F

    .line 10
    .line 11
    iget v5, p0, Lwlh;->e:F

    .line 12
    .line 13
    iget v6, p0, Lwlh;->f:F

    .line 14
    .line 15
    iget v7, p0, Lwlh;->g:I

    .line 16
    .line 17
    iget v8, p0, Lwlh;->h:F

    .line 18
    .line 19
    invoke-direct/range {v0 .. v8}, Lwkb;-><init>(FFFFFFIF)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lwlh;->a:F

    .line 3
    .line 4
    const/high16 v0, 0x3f800000    # 1.0f

    .line 5
    .line 6
    iput v0, p0, Lwlh;->h:F

    .line 7
    .line 8
    return-void
.end method
