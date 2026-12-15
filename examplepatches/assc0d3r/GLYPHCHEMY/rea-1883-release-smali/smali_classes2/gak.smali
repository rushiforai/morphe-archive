.class public final synthetic Lgak;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Ljava/util/List;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:I

.field public final synthetic d:Luhx;

.field public final synthetic e:Lfzt;


# direct methods
.method public synthetic constructor <init>(Ljava/util/List;Ljava/lang/String;ILuhx;Lfzt;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgak;->a:Ljava/util/List;

    .line 5
    .line 6
    iput-object p2, p0, Lgak;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput p3, p0, Lgak;->c:I

    .line 9
    .line 10
    iput-object p4, p0, Lgak;->d:Luhx;

    .line 11
    .line 12
    iput-object p5, p0, Lgak;->e:Lfzt;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 6

    .line 1
    move-object v0, p1

    .line 2
    check-cast v0, Lfza;

    .line 3
    .line 4
    iget-object v1, p0, Lgak;->a:Ljava/util/List;

    .line 5
    .line 6
    iget-object v2, p0, Lgak;->b:Ljava/lang/String;

    .line 7
    .line 8
    iget v3, p0, Lgak;->c:I

    .line 9
    .line 10
    iget-object v4, p0, Lgak;->d:Luhx;

    .line 11
    .line 12
    iget-object v5, p0, Lgak;->e:Lfzt;

    .line 13
    .line 14
    invoke-interface/range {v0 .. v5}, Lfza;->r(Ljava/util/List;Ljava/lang/String;ILuhx;Lfzt;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method
