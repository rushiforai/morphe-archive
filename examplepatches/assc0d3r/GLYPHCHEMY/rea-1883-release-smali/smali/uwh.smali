.class public final Luwh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;

.field private final e:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luwh;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Luwh;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Luwh;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Luwh;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Luwh;->e:Labug;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Lvet;
    .locals 7

    .line 1
    new-instance v0, Lvet;

    .line 2
    .line 3
    iget-object v1, p0, Luwh;->a:Labug;

    .line 4
    .line 5
    iget-object v2, p0, Luwh;->b:Labug;

    .line 6
    .line 7
    iget-object v3, p0, Luwh;->c:Labug;

    .line 8
    .line 9
    iget-object v4, p0, Luwh;->d:Labug;

    .line 10
    .line 11
    iget-object v5, p0, Luwh;->e:Labug;

    .line 12
    .line 13
    const/4 v6, 0x0

    .line 14
    invoke-direct/range {v0 .. v6}, Lvet;-><init>(Lactd;Lactd;Lactd;Lactd;Lactd;[B)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Luwh;->a()Lvet;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
