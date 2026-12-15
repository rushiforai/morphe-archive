.class public Ljpc;
.super Lojv;
.source "PG"

# interfaces
.implements Ljpp;
.implements Lpns;
.implements Lobz;


# instance fields
.field public a:Lqge;

.field public b:Z

.field private c:Lpoa;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Ljpc;->b:Z

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final synthetic H(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 3

    .line 1
    move-object v0, p0

    .line 2
    iget-object p0, v0, Ljpc;->c:Lpoa;

    .line 3
    .line 4
    move-object v1, p7

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    new-instance p7, Ljpb;

    .line 8
    .line 9
    iget-boolean v2, v0, Ljpc;->b:Z

    .line 10
    .line 11
    invoke-direct {p7, v0, v1, v2}, Ljpb;-><init>(Ljpc;Lpnr;Z)V

    .line 12
    .line 13
    .line 14
    invoke-virtual/range {p0 .. p7}, Lpoa;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    invoke-interface {v1, p4, p0, p0}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 20
    .line 21
    .line 22
    :goto_0
    return-void
.end method

.method public final synthetic K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ljpc;->c:Lpoa;

    .line 3
    .line 4
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Ljpc;->a:Lqge;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string p2, "currentKeyboardType = "

    .line 12
    .line 13
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "AccessorySymbolExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic hi(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final if()V
    .locals 3

    .line 1
    new-instance v0, Lpoa;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const v2, 0x7f170047

    .line 8
    .line 9
    .line 10
    invoke-direct {v0, p0, v1, v2}, Lpoa;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Ljpc;->c:Lpoa;

    .line 14
    .line 15
    return-void
.end method
