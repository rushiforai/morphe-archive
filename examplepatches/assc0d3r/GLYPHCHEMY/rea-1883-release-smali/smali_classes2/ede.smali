.class public final Lede;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwd;


# instance fields
.field private final a:Lebv;

.field private final b:Ljava/util/List;

.field private final c:Ldyz;

.field private final d:Lgna;


# direct methods
.method public constructor <init>(Ljava/util/List;Ldyz;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lebv;

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    invoke-direct {v0, v1}, Lebv;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lede;->a:Lebv;

    .line 11
    .line 12
    iput-object p1, p0, Lede;->b:Ljava/util/List;

    .line 13
    .line 14
    iput-object p2, p0, Lede;->c:Ldyz;

    .line 15
    .line 16
    new-instance v0, Lgna;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    invoke-direct {v0, p1, p2, v1}, Lgna;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lede;->d:Lgna;

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;IILdwb;)Ldyk;
    .locals 3

    .line 1
    iget-object v0, p0, Lede;->d:Lgna;

    .line 2
    .line 3
    iget-object v1, v0, Lgna;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p1, Landroid/os/ParcelFileDescriptor;

    .line 6
    .line 7
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-nez v2, :cond_0

    .line 12
    .line 13
    iget-object v0, v0, Lgna;->b:Ljava/lang/Object;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    new-instance v2, Ldwy;

    .line 18
    .line 19
    invoke-direct {v2, p1}, Ldwy;-><init>(Landroid/os/ParcelFileDescriptor;)V

    .line 20
    .line 21
    .line 22
    check-cast v0, Ldyz;

    .line 23
    .line 24
    invoke-static {v1, v2, v0}, Lfhf;->R(Ljava/util/List;Ldwy;Ldyz;)I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    invoke-static {v0, p4}, Lgna;->v(ILdwb;)Ldwb;

    .line 29
    .line 30
    .line 31
    move-result-object p4

    .line 32
    :cond_0
    new-instance v0, Ldef;

    .line 33
    .line 34
    const/4 v1, 0x3

    .line 35
    invoke-direct {v0, p1, v1}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/concurrent/Callable;)Landroid/graphics/ImageDecoder$Source;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    iget-object p0, p0, Lede;->a:Lebv;

    .line 43
    .line 44
    invoke-virtual {p0, p1, p2, p3, p4}, Lebv;->c(Landroid/graphics/ImageDecoder$Source;IILdwb;)Ldyk;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    return-object p0
.end method

.method public final bridge synthetic b(Ljava/lang/Object;Ldwb;)Z
    .locals 2

    .line 1
    check-cast p1, Landroid/os/ParcelFileDescriptor;

    .line 2
    .line 3
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 4
    .line 5
    const/16 v1, 0x1d

    .line 6
    .line 7
    if-lt v0, v1, :cond_0

    .line 8
    .line 9
    invoke-static {p2}, Lfhf;->A(Ldwb;)Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-nez p2, :cond_0

    .line 14
    .line 15
    invoke-static {p1}, Lfhf;->B(Landroid/os/ParcelFileDescriptor;)Z

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    iget-object p2, p0, Lede;->b:Ljava/util/List;

    .line 22
    .line 23
    new-instance v0, Ldwy;

    .line 24
    .line 25
    invoke-direct {v0, p1}, Ldwy;-><init>(Landroid/os/ParcelFileDescriptor;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lede;->c:Ldyz;

    .line 29
    .line 30
    invoke-static {p2, v0, p0}, Lfhf;->U(Ljava/util/List;Ldwy;Ldyz;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-static {p0}, Lfhf;->C(Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;)Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    const/4 p0, 0x0

    .line 40
    :goto_0
    return p0
.end method
