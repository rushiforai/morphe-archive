package app.voidhack.extension.applemusic.discord;

@Descriptor(value="com.discord.socialsdk.rpc.IDiscordRpcConnection")
interface IRpcConnection {
    void sendFrame(String frame);
    void disconnect();
}
