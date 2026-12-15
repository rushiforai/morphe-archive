.class public final Lsop;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsnw;


# instance fields
.field private final a:Lsoo;


# direct methods
.method public constructor <init>(Llhc;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, "enhanced-voice-dictation-corrections"

    .line 5
    .line 6
    invoke-virtual {p1, v0}, Llhc;->X(Ljava/lang/String;)Lsoo;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lsop;->a:Lsoo;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final synthetic a(Lesx;)Lwze;
    .locals 0

    .line 1
    sget-object p0, Lxei;->b:Lwze;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lesx;ILjava/lang/String;Lwyx;)Lablw;
    .locals 1

    .line 1
    sget-object v0, Lspg;->h:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    sget-object p0, Lablw;->a:Lablw;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object p0, p0, Lsop;->a:Lsoo;

    .line 19
    .line 20
    invoke-virtual {p0, p1, p2, p3, p4}, Lsoo;->b(Lesx;ILjava/lang/String;Lwyx;)Lablw;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    :goto_0
    return-object p0
.end method
