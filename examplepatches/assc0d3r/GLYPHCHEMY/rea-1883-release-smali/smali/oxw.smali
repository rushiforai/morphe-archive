.class public final synthetic Loxw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyc;


# instance fields
.field public final synthetic a:Loya;

.field public final synthetic b:Ladxy;


# direct methods
.method public synthetic constructor <init>(Loya;Ladxy;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loxw;->a:Loya;

    .line 5
    .line 6
    iput-object p2, p0, Loxw;->b:Ladxy;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object v0, p0, Loxw;->a:Loya;

    .line 2
    .line 3
    iget-boolean v1, v0, Loya;->d:Z

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Loxw;->b:Ladxy;

    .line 8
    .line 9
    iget-object p0, p0, Ladxy;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/hint/CentralizedHintManager;

    .line 12
    .line 13
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/hint/CentralizedHintManager;->a:Loxu;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Loxu;->d(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    iput-object p0, v0, Loya;->b:Ljava/lang/String;

    .line 22
    .line 23
    return-void
.end method
