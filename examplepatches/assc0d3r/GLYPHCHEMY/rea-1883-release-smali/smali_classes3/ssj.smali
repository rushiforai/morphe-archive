.class public final synthetic Lssj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p3, p0, Lssj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lssj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lssj;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lrva;Landroid/graphics/Bitmap;I)V
    .locals 0

    .line 11
    iput p3, p0, Lssj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lssj;->b:Ljava/lang/Object;

    iput-object p2, p0, Lssj;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lssj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lssj;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v0, Ltte;

    .line 11
    .line 12
    iget-object v0, v0, Ltte;->a:Lucg;

    .line 13
    .line 14
    invoke-virtual {v0}, Lucg;->C()Lya;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sget-object v1, Lttp;->a:Lttp;

    .line 19
    .line 20
    const-class v1, Llcs;

    .line 21
    .line 22
    new-instance v6, Landroid/os/Bundle;

    .line 23
    .line 24
    invoke-virtual {v1}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-direct {v6, v1}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lssj;->b:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v1, Lttp;->b:Llcs;

    .line 34
    .line 35
    const-string v2, "java.lang.String"

    .line 36
    .line 37
    invoke-static {v2}, Llct;->a(Ljava/lang/String;)Llct;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    const-string v3, "key"

    .line 42
    .line 43
    invoke-interface {v1, v6, v3, p0, v2}, Llcs;->c(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V

    .line 44
    .line 45
    .line 46
    const-string p0, "java.lang.Void"

    .line 47
    .line 48
    invoke-static {p0}, Llct;->a(Ljava/lang/String;)Llct;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    new-instance v7, Llce;

    .line 53
    .line 54
    invoke-direct {v7, v1, p0}, Llce;-><init>(Llcs;Llct;)V

    .line 55
    .line 56
    .line 57
    iget-object p0, v0, Lya;->a:Ljava/lang/Object;

    .line 58
    .line 59
    iget-object v8, v7, Llce;->c:Lyco;

    .line 60
    .line 61
    check-cast p0, Llbv;

    .line 62
    .line 63
    invoke-virtual {p0}, Llbv;->a()Llcd;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    const-wide v3, -0x3098796f114221f1L    # -3.325297910010015E74

    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    const/4 v5, 0x7

    .line 73
    invoke-virtual/range {v2 .. v8}, Llcd;->p(JILandroid/os/Bundle;Llce;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_0
    sget-object v0, Lrvc;->a:Laeaf;

    .line 78
    .line 79
    iget-object v0, p0, Lssj;->a:Ljava/lang/Object;

    .line 80
    .line 81
    iget-object p0, p0, Lssj;->b:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast v0, Landroid/graphics/Bitmap;

    .line 84
    .line 85
    invoke-interface {p0, v0}, Lrva;->a(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;

    .line 86
    .line 87
    .line 88
    move-result-object v8

    .line 89
    goto :goto_0

    .line 90
    :cond_1
    iget-object v0, p0, Lssj;->b:Ljava/lang/Object;

    .line 91
    .line 92
    iget-object p0, p0, Lssj;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast p0, Lwyx;

    .line 95
    .line 96
    check-cast v0, Ljava/lang/String;

    .line 97
    .line 98
    invoke-static {p0, v0}, Lssm;->a(Lwyx;Ljava/lang/String;)Letv;

    .line 99
    .line 100
    .line 101
    move-result-object v8

    .line 102
    :goto_0
    return-object v8
.end method
