.class public final Ldlv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladci;


# instance fields
.field public final synthetic a:Ldmf;

.field final synthetic b:Ldmf;

.field private final synthetic c:Ladci;


# direct methods
.method public constructor <init>(Ldmf;Ladci;)V
    .locals 1

    .line 1
    const-string v0, "scope"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldlv;->b:Ldmf;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Ldlv;->a:Ldmf;

    .line 12
    .line 13
    iput-object p2, p0, Ldlv;->c:Ladci;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final jF()Lacwc;
    .locals 0

    .line 1
    iget-object p0, p0, Ldlv;->c:Ladci;

    .line 2
    .line 3
    invoke-interface {p0}, Ladci;->jF()Lacwc;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
