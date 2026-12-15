.class public final Lgwq;
.super Lcjs;
.source "PG"


# instance fields
.field private final c:Lgui;


# direct methods
.method public constructor <init>(Lgui;)V
    .locals 2

    .line 1
    const/4 v0, 0x6

    .line 2
    const/4 v1, 0x7

    .line 3
    invoke-direct {p0, v0, v1}, Lcjs;-><init>(II)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgwq;->c:Lgui;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lckz;)V
    .locals 8

    .line 1
    const-string v0, "ALTER TABLE image_files ADD COLUMN backup INTEGER NOT NULL DEFAULT 0"

    .line 2
    .line 3
    invoke-interface {p1, v0}, Lckz;->g(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "image/webp.wasticker"

    .line 7
    .line 8
    filled-new-array {v0}, [Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const-string v1, "UPDATE image_files SET backup = 1 WHERE mimeType != ? AND parentExternalImage IS NULL"

    .line 13
    .line 14
    invoke-interface {p1, v1, v0}, Lckz;->h(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    new-instance v0, Lcky;

    .line 18
    .line 19
    const-string v1, "SELECT id, path FROM image_files"

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    invoke-direct {v0, v1, v2}, Lcky;-><init>(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    move-object v1, p1

    .line 26
    check-cast v1, Lcli;

    .line 27
    .line 28
    invoke-virtual {v1, v0}, Lcli;->b(Lclf;)Landroid/database/Cursor;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    :goto_0
    :try_start_0
    invoke-interface {v0}, Landroid/database/Cursor;->moveToNext()Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-eqz v1, :cond_0

    .line 37
    .line 38
    const/4 v1, 0x0

    .line 39
    invoke-interface {v0, v1}, Landroid/database/Cursor;->getInt(I)I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    const/4 v4, 0x1

    .line 44
    invoke-interface {v0, v4}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    iget-object v6, p0, Lgwq;->c:Lgui;

    .line 49
    .line 50
    new-array v7, v1, [Ljava/lang/String;

    .line 51
    .line 52
    invoke-static {v5, v7}, Lj$/nio/file/Paths;->get(Ljava/lang/String;[Ljava/lang/String;)Lj$/nio/file/Path;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    invoke-virtual {v6, v5}, Lgui;->g(Lj$/nio/file/Path;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    const-string v6, "UPDATE image_files SET path = ? WHERE id = ?"

    .line 61
    .line 62
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    const/4 v7, 0x2

    .line 67
    new-array v7, v7, [Ljava/lang/Object;

    .line 68
    .line 69
    aput-object v5, v7, v1

    .line 70
    .line 71
    aput-object v3, v7, v4

    .line 72
    .line 73
    invoke-interface {p1, v6, v7}, Lckz;->h(Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_0
    invoke-static {v0, v2}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 83
    :catchall_1
    move-exception p1

    .line 84
    invoke-static {v0, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 85
    .line 86
    .line 87
    throw p1
.end method
