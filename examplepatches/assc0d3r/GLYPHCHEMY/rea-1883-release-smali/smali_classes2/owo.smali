.class final Lowo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwk;


# instance fields
.field private final a:Laawg;

.field private final b:Ljava/lang/Class;

.field private final c:Ljava/util/function/Function;


# direct methods
.method public constructor <init>(Laawg;Ljava/lang/Class;Ljava/util/function/Function;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lowo;->a:Laawg;

    .line 5
    .line 6
    iput-object p2, p0, Lowo;->b:Ljava/lang/Class;

    .line 7
    .line 8
    iput-object p3, p0, Lowo;->c:Ljava/util/function/Function;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Class;
    .locals 0

    .line 1
    iget-object p0, p0, Lowo;->b:Ljava/lang/Class;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final eo()V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lduk;Ldwj;)V
    .locals 0

    .line 1
    :try_start_0
    iget-object p1, p0, Lowo;->c:Ljava/util/function/Function;

    .line 2
    .line 3
    iget-object p0, p0, Lowo;->a:Laawg;

    .line 4
    .line 5
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    invoke-interface {p2, p0}, Ldwj;->b(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :catch_0
    move-exception p0

    .line 14
    invoke-interface {p2, p0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 15
    .line 16
    .line 17
    :goto_0
    return-void
.end method

.method public final g()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
