package app.voidhack.extension.applemusic.discord;

import app.voidhack.extension.applemusic.discord.IRpcCallback;
import app.voidhack.extension.applemusic.discord.IRpcConnection;

@Descriptor(value="com.discord.socialsdk.rpc.IDiscordRpcService")
interface IRpcService {
    IRpcConnection connect(long applicationId, String version, IRpcCallback callback);
}
