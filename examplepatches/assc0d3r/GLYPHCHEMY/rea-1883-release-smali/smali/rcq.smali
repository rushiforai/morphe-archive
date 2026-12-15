.class public final Lrcq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lwze;

.field private static final b:Laayc;

.field private static final c:Laayc;

.field private static final d:Laayc;

.field private static final e:Laayc;


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    sget-object v1, Laayc;->c:Laayc;

    .line 2
    .line 3
    sput-object v1, Lrcq;->b:Laayc;

    .line 4
    .line 5
    sput-object v1, Lrcq;->c:Laayc;

    .line 6
    .line 7
    sget-object v5, Laayc;->h:Laayc;

    .line 8
    .line 9
    sput-object v5, Lrcq;->d:Laayc;

    .line 10
    .line 11
    sget-object v7, Laayc;->b:Laayc;

    .line 12
    .line 13
    sput-object v7, Lrcq;->e:Laayc;

    .line 14
    .line 15
    const-string v4, "_blob_"

    .line 16
    .line 17
    const-string v6, "_hash_"

    .line 18
    .line 19
    const-string v0, "_id_"

    .line 20
    .line 21
    const-string v2, "_timestamp_"

    .line 22
    .line 23
    move-object v3, v1

    .line 24
    invoke-static/range {v0 .. v7}, Lwze;->n(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Lrcq;->a:Lwze;

    .line 29
    .line 30
    return-void
.end method
