.class public final synthetic Luow;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lupa;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Lumm;

.field public final synthetic d:I


# direct methods
.method public synthetic constructor <init>(Lupa;Ljava/lang/String;Lumm;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luow;->a:Lupa;

    .line 5
    .line 6
    iput-object p2, p0, Luow;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Luow;->c:Lumm;

    .line 9
    .line 10
    iput p4, p0, Luow;->d:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 2

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Luow;->a:Lupa;

    .line 4
    .line 5
    iget-object v0, p1, Lupa;->k:Luip;

    .line 6
    .line 7
    iget-object v1, p0, Luow;->b:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Luip;->f(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Luow;->c:Lumm;

    .line 13
    .line 14
    iget p0, p0, Luow;->d:I

    .line 15
    .line 16
    invoke-virtual {p1, v1, v0, p0}, Lupa;->i(Ljava/lang/String;Lumm;I)V

    .line 17
    .line 18
    .line 19
    sget-object p0, Lybx;->a:Lycb;

    .line 20
    .line 21
    return-object p0
.end method
