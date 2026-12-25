.class public Le/e/a/DurationBridge;
.super Ljava/lang/Object;
.method public static add(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Le/e/a/LocalPlaylistData;)V
 .registers 7
 invoke-static/range {p0 .. p6}, Le/e/a/LocalPlaylists;->lambda$10(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Le/e/a/LocalPlaylistData;)V
 return-void
.end method
.method public static fill(Lorg/json/JSONArray;Ljava/util/Map;)I
 .registers 2
 invoke-static {p0,p1}, Le/e/a/PlaylistLength263;->fill(Lorg/json/JSONArray;Ljava/util/Map;)I
 move-result p0
 return p0
.end method
