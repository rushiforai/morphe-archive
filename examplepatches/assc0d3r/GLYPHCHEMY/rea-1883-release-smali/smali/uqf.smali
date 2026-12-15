.class public final synthetic Luqf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luen;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lukd;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Luld;

.field public final synthetic d:J

.field public final synthetic e:Lukj;


# direct methods
.method public synthetic constructor <init>(Lukd;Ljava/lang/String;Luld;JLukj;I)V
    .locals 0

    .line 1
    iput p7, p0, Luqf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luqf;->a:Lukd;

    .line 7
    .line 8
    iput-object p2, p0, Luqf;->b:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p3, p0, Luqf;->c:Luld;

    .line 11
    .line 12
    iput-wide p4, p0, Luqf;->d:J

    .line 13
    .line 14
    iput-object p6, p0, Luqf;->e:Lukj;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget v0, p0, Luqf;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Luog;

    .line 7
    .line 8
    iget-object v6, p0, Luqf;->e:Lukj;

    .line 9
    .line 10
    iget-wide v4, p0, Luqf;->d:J

    .line 11
    .line 12
    iget-object v3, p0, Luqf;->c:Luld;

    .line 13
    .line 14
    iget-object v2, p0, Luqf;->b:Ljava/lang/String;

    .line 15
    .line 16
    iget-object v1, p0, Luqf;->a:Lukd;

    .line 17
    .line 18
    invoke-interface/range {v0 .. v6}, Luog;->e(Lukd;Ljava/lang/String;Luld;JLukj;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move-object v0, p1

    .line 23
    check-cast v0, Luog;

    .line 24
    .line 25
    iget-object v6, p0, Luqf;->e:Lukj;

    .line 26
    .line 27
    iget-wide v4, p0, Luqf;->d:J

    .line 28
    .line 29
    iget-object v3, p0, Luqf;->c:Luld;

    .line 30
    .line 31
    iget-object v2, p0, Luqf;->b:Ljava/lang/String;

    .line 32
    .line 33
    iget-object v1, p0, Luqf;->a:Lukd;

    .line 34
    .line 35
    invoke-interface/range {v0 .. v6}, Luog;->e(Lukd;Ljava/lang/String;Luld;JLukj;)V

    .line 36
    .line 37
    .line 38
    :goto_0
    return-void
.end method
