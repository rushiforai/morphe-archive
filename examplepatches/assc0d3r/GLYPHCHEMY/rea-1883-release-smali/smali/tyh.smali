.class public final synthetic Ltyh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ltyt;

.field public final synthetic b:Z


# direct methods
.method public synthetic constructor <init>(Ltyt;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Ltyh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltyh;->a:Ltyt;

    .line 7
    .line 8
    iput-boolean p2, p0, Ltyh;->b:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 1

    .line 1
    iget v0, p0, Ltyh;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ljava/lang/Void;

    .line 6
    .line 7
    iget-object p1, p0, Ltyh;->a:Ltyt;

    .line 8
    .line 9
    iget-object v0, p1, Ltyt;->c:Lubk;

    .line 10
    .line 11
    iget-boolean p0, p0, Ltyh;->b:Z

    .line 12
    .line 13
    iget-object p1, p1, Ltyt;->g:Lyah;

    .line 14
    .line 15
    invoke-virtual {v0, p0, p1}, Lubk;->c(ZLyah;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    check-cast p1, Ljava/lang/Void;

    .line 21
    .line 22
    iget-object p1, p0, Ltyh;->a:Ltyt;

    .line 23
    .line 24
    iget-object v0, p1, Ltyt;->c:Lubk;

    .line 25
    .line 26
    iget-boolean p0, p0, Ltyh;->b:Z

    .line 27
    .line 28
    iget-object p1, p1, Ltyt;->g:Lyah;

    .line 29
    .line 30
    invoke-virtual {v0, p0, p1}, Lubk;->c(ZLyah;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :goto_0
    return-object p0
.end method
