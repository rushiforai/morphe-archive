.class public Lphn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpi;


# instance fields
.field public final a:Lwyx;


# direct methods
.method public constructor <init>(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lphn;->a:Lwyx;

    .line 9
    .line 10
    return-void
.end method

.method public static a()Lwyx;
    .locals 2

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lphn;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lphn;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v0, v0, Lphn;->a:Lwyx;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object v0, Lxed;->a:Lwyx;

    .line 19
    .line 20
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final b()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 49
    invoke-static {p0, p1}, Lqua;->d(Lqpi;Landroid/util/Printer;)V

    return-void
.end method

.method public final dump(Loby;Landroid/util/Printer;Z)V
    .locals 3

    .line 1
    iget-object p0, p0, Lphn;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result p3

    .line 7
    new-instance v0, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v1, "size = "

    .line 10
    .line 11
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p3

    .line 21
    invoke-interface {p2, p3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    new-instance p3, Loca;

    .line 25
    .line 26
    invoke-direct {p3, p2}, Loca;-><init>(Landroid/util/Printer;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    const/4 v1, 0x0

    .line 34
    :goto_0
    if-ge v1, v0, :cond_0

    .line 35
    .line 36
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    check-cast v2, Lpho;

    .line 41
    .line 42
    invoke-static {p1, p2, p3, v2}, Lobx;->d(Loby;Landroid/util/Printer;Landroid/util/Printer;Lobz;)Z

    .line 43
    .line 44
    .line 45
    add-int/lit8 v1, v1, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "EnabledInputMethodEntriesNotification"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lphn;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v2, "size"

    .line 12
    .line 13
    invoke-virtual {p0, v2, v1}, Lwrj;->f(Ljava/lang/String;I)V

    .line 14
    .line 15
    .line 16
    const-string v1, "enabledInputMethodEntries"

    .line 17
    .line 18
    invoke-virtual {v0}, Lwyx;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {p0, v1, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Lwrj;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0
.end method
