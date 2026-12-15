.class public final synthetic Lpel;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpdx;


# instance fields
.field public final synthetic a:Lpeo;

.field public final synthetic b:Lqge;

.field public final synthetic c:Lpdx;

.field public final synthetic d:Lpnq;


# direct methods
.method public synthetic constructor <init>(Lpeo;Lqge;Lpdx;Lpnq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpel;->a:Lpeo;

    .line 5
    .line 6
    iput-object p2, p0, Lpel;->b:Lqge;

    .line 7
    .line 8
    iput-object p3, p0, Lpel;->c:Lpdx;

    .line 9
    .line 10
    iput-object p4, p0, Lpel;->d:Lpnq;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lpel;->a:Lpeo;

    .line 2
    .line 3
    iget-object p2, p0, Lpel;->b:Lqge;

    .line 4
    .line 5
    iget-object p3, p0, Lpel;->c:Lpdx;

    .line 6
    .line 7
    iget-boolean v0, p1, Lpeo;->h:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    invoke-interface {p3, p0, p0, p2}, Lpdx;->a(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object p0, p0, Lpel;->d:Lpnq;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    invoke-virtual {p1, p2, p3, p0, v0}, Lpeo;->g(Lqge;Lpdx;Lpnq;Z)V

    .line 20
    .line 21
    .line 22
    :goto_0
    return-void
.end method
