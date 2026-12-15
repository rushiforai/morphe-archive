.class public final synthetic Lstb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field public final synthetic a:Ljava/util/function/BiFunction;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Lssy;


# direct methods
.method public synthetic constructor <init>(Ljava/util/function/BiFunction;Ljava/lang/Object;Lssy;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lstb;->a:Ljava/util/function/BiFunction;

    .line 5
    .line 6
    iput-object p2, p0, Lstb;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p3, p0, Lstb;->c:Lssy;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Lstb;->a:Ljava/util/function/BiFunction;

    .line 2
    .line 3
    iget-object v1, p0, Lstb;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object p0, p0, Lstb;->c:Lssy;

    .line 6
    .line 7
    invoke-static {v0, v1, p0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/function/BiFunction;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lycb;

    .line 12
    .line 13
    return-object p0
.end method
