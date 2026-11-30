.class public LX/dپΡΩ丯乍乡ظ乣丿丳э丟юΓЧгب世Λ乗乊乛专;
.super Ljava/lang/Object;

.method public static a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/io/InputStream;
    .locals 1

    # The local filter owns this hook. Do not pass its result through the frozen
    # module: b8.w consumes the source and can return that exhausted source on
    # a non-JSON response or an exception. Ineligible endpoints remain untouched.
    check-cast p2, Ljava/io/InputStream;
    invoke-static {p1, p2}, LX/LocalSponsoredFilter;->stream(Ljava/lang/Object;Ljava/io/InputStream;)Ljava/io/InputStream;
    move-result-object v0
    return-object v0
.end method
