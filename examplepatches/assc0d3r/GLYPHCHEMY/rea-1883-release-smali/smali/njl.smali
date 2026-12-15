.class public final Lnjl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnjb;


# instance fields
.field private final a:Laawz;


# direct methods
.method public constructor <init>(Laawz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnjl;->a:Laawz;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/io/InputStream;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Lnjl;->a:Laawz;

    .line 2
    .line 3
    invoke-virtual {p0}, Laawz;->R()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Laawt;->a()Laawt;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {p0, p1, v0}, Laavo;->F(Ljava/io/InputStream;Laawt;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final synthetic b(Ljava/io/OutputStream;Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p2, Laaxe;

    .line 2
    .line 3
    invoke-virtual {p2, p1}, Laavp;->i(Ljava/io/OutputStream;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
