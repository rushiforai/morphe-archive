.class public final synthetic Ltid;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Ltii;

.field public final synthetic b:Ljava/util/function/Consumer;


# direct methods
.method public synthetic constructor <init>(Ltii;Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltid;->a:Ltii;

    .line 5
    .line 6
    iput-object p2, p0, Ltid;->b:Ljava/util/function/Consumer;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    .line 1
    sget-object v0, Ltil;->a:Lxhg;

    .line 2
    .line 3
    iget-object v0, p0, Ltid;->a:Ltii;

    .line 4
    .line 5
    iget-object v1, v0, Ltii;->m:Lacjv;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    iput-boolean v2, v0, Ltii;->e:Z

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    iput-object v2, v0, Ltii;->m:Lacjv;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Ltid;->b:Ljava/util/function/Consumer;

    .line 16
    .line 17
    invoke-static {p0, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method
