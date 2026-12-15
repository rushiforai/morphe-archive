.class public final Llmm;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Landroid/accounts/Account;

.field public b:Lazq;

.field public c:Ljava/lang/String;

.field public d:Ljava/lang/String;

.field private final e:Lmfw;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lmfw;->b:Lmfw;

    .line 5
    .line 6
    iput-object v0, p0, Llmm;->e:Lmfw;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Llmn;
    .locals 7

    .line 1
    new-instance v0, Llmn;

    .line 2
    .line 3
    iget-object v1, p0, Llmm;->a:Landroid/accounts/Account;

    .line 4
    .line 5
    iget-object v2, p0, Llmm;->b:Lazq;

    .line 6
    .line 7
    iget-object v4, p0, Llmm;->c:Ljava/lang/String;

    .line 8
    .line 9
    iget-object v5, p0, Llmm;->d:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v6, p0, Llmm;->e:Lmfw;

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    invoke-direct/range {v0 .. v6}, Llmn;-><init>(Landroid/accounts/Account;Ljava/util/Set;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;Lmfw;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
