.class public final Labtm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labtv;


# instance fields
.field public final a:Lceo;

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lceo;Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Labtm;->a:Lceo;

    .line 5
    .line 6
    iput-object p2, p0, Labtm;->b:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public static a(Lceo;Ljava/lang/Object;)Lcem;
    .locals 3

    .line 1
    new-instance v0, Lcem;

    .line 2
    .line 3
    new-instance v1, Labsz;

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    invoke-direct {v1, p1, v2}, Labsz;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    invoke-direct {v0, p0, v1}, Lcem;-><init>(Lceo;Lcej;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method


# virtual methods
.method public final bridge synthetic b()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Labtm;->a:Lceo;

    .line 2
    .line 3
    iget-object p0, p0, Labtm;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {v0, p0}, Labtm;->a(Lceo;Ljava/lang/Object;)Lcem;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-class v0, Labtk;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lcem;->a(Ljava/lang/Class;)Lceh;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Labtk;

    .line 16
    .line 17
    iget-object p0, p0, Labtk;->a:Labsr;

    .line 18
    .line 19
    return-object p0
.end method
