.class public final Labsv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcej;


# static fields
.field public static final a:Lces;


# instance fields
.field private final b:Ljava/util/Map;

.field private final c:Lcej;

.field private final d:Lcej;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Labtp;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labsv;->a:Lces;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/util/Map;Lcej;Leuh;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Labsv;->b:Ljava/util/Map;

    .line 5
    .line 6
    iput-object p2, p0, Labsv;->c:Lcej;

    .line 7
    .line 8
    new-instance p1, Labsz;

    .line 9
    .line 10
    const/4 p2, 0x1

    .line 11
    invoke-direct {p1, p0, p3, p2}, Labsz;-><init>(Labsv;Leuh;I)V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Labsv;->d:Lcej;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Class;)Lceh;
    .locals 1

    .line 1
    iget-object v0, p0, Labsv;->b:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-static {p1}, Lcdv;->e(Ljava/lang/Class;)Lceh;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object p0, p0, Labsv;->c:Lcej;

    .line 15
    .line 16
    invoke-interface {p0, p1}, Lcej;->a(Ljava/lang/Class;)Lceh;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Class;Lcet;)Lceh;
    .locals 1

    .line 1
    iget-object v0, p0, Labsv;->b:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Labsv;->d:Lcej;

    .line 10
    .line 11
    invoke-interface {p0, p1, p2}, Lcej;->b(Ljava/lang/Class;Lcet;)Lceh;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object p0, p0, Labsv;->c:Lcej;

    .line 17
    .line 18
    invoke-interface {p0, p1, p2}, Lcej;->b(Ljava/lang/Class;Lcet;)Lceh;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final synthetic d(Laczr;Lcet;)Lceh;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lcdv;->d(Lcej;Laczr;Lcet;)Lceh;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
