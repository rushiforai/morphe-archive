.class public final Lzxx;
.super Laasx;
.source "PG"


# static fields
.field public static final synthetic a:I


# instance fields
.field private final h:Lzxy;


# direct methods
.method public constructor <init>(Lzxy;ILzyk;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Lzxt;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0, p2, v0, p3}, Laasx;-><init>(IILaasu;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lzxx;->h:Lzxy;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Lepa;Lepi;)Leph;
    .locals 0

    .line 1
    invoke-static {p1}, Lerr;->a(Lepa;)Laavh;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p2}, Laavh;->H(Lepi;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Laavh;->G()Lerr;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-static {p0}, Lerq;->h(Lerr;)Lerq;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final b()Lycb;
    .locals 0

    .line 1
    invoke-super {p0}, Laasx;->j()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic c(Ljava/lang/Object;Lzxw;)Ljava/lang/Object;
    .locals 3

    .line 1
    check-cast p1, Lzxz;

    .line 2
    .line 3
    iget-object v0, p1, Lzxz;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget-object p0, p0, Lzxx;->h:Lzxy;

    .line 6
    .line 7
    iget p0, p0, Lzxy;->a:I

    .line 8
    .line 9
    invoke-static {v0}, Lero;->a(Ljava/lang/String;)Lern;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/4 v1, 0x1

    .line 14
    if-eq p0, v1, :cond_0

    .line 15
    .line 16
    const/4 v2, 0x2

    .line 17
    if-eq p0, v2, :cond_1

    .line 18
    .line 19
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 20
    .line 21
    const-string p2, "Unsupported input type: "

    .line 22
    .line 23
    invoke-static {p0, p2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    throw p1

    .line 31
    :cond_0
    move v2, v1

    .line 32
    :cond_1
    invoke-virtual {v0, v2}, Lern;->d(I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p1}, Lzxu;->a()I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    invoke-virtual {v0, p0}, Lern;->c(I)V

    .line 40
    .line 41
    .line 42
    iget p0, p1, Lzxz;->b:I

    .line 43
    .line 44
    invoke-virtual {v0, p0}, Lern;->b(I)V

    .line 45
    .line 46
    .line 47
    if-eqz p2, :cond_2

    .line 48
    .line 49
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    new-instance p0, Lzyc;

    .line 53
    .line 54
    invoke-direct {p0, p2, v1}, Lzyc;-><init>(Lzxw;I)V

    .line 55
    .line 56
    .line 57
    iput-object p0, v0, Lern;->b:Lers;

    .line 58
    .line 59
    :cond_2
    invoke-virtual {v0}, Lern;->a()Lero;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    return-object p0
.end method

.method protected final synthetic d(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    check-cast p1, Lerp;

    .line 2
    .line 3
    new-instance p0, Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v0, Ljava/util/HashSet;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 11
    .line 12
    .line 13
    iget-object p1, p1, Lerp;->a:Lwyx;

    .line 14
    .line 15
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    const/4 v2, 0x0

    .line 20
    :goto_0
    if-ge v2, v1, :cond_1

    .line 21
    .line 22
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    check-cast v3, Lert;

    .line 27
    .line 28
    iget-object v4, v3, Lert;->a:Ljava/lang/String;

    .line 29
    .line 30
    invoke-interface {v0, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    if-nez v5, :cond_0

    .line 35
    .line 36
    invoke-interface {v0, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    iget v3, v3, Lert;->b:F

    .line 40
    .line 41
    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 46
    .line 47
    .line 48
    move-result v5

    .line 49
    int-to-float v5, v5

    .line 50
    div-float/2addr v3, v5

    .line 51
    new-instance v5, Lzyb;

    .line 52
    .line 53
    invoke-direct {v5, v4, v3}, Lzyb;-><init>(Ljava/lang/String;F)V

    .line 54
    .line 55
    .line 56
    invoke-interface {p0, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_1
    new-instance p1, Lutv;

    .line 63
    .line 64
    const/16 v0, 0x11

    .line 65
    .line 66
    invoke-direct {p1, v0}, Lutv;-><init>(I)V

    .line 67
    .line 68
    .line 69
    invoke-static {p1}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-static {p1}, Lj$/util/Comparator$-EL;->reversed(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    invoke-static {p1, p0}, Lwyx;->D(Ljava/util/Comparator;Ljava/lang/Iterable;)Lwyx;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    new-instance p1, Lzya;

    .line 82
    .line 83
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-direct {p1, p0}, Lzya;-><init>(Lwyx;)V

    .line 88
    .line 89
    .line 90
    return-object p1
.end method
