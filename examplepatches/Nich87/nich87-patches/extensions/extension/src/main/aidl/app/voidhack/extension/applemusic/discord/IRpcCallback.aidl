package app.voidhack.extension.applemusic.discord;

@Descriptor(value="com.discord.socialsdk.rpc.IDiscordRpcCallback")
interface IRpcCallback {
    void onFrame(String frame);
    void onClose(int code, String reason);
}
