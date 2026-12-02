import org.bouncycastle.jce.provider.BouncyCastleProvider;

class BouncyProviderVersion {
    public static void main(String[] args) {
        var provider = new BouncyCastleProvider();
        System.out.println(provider.getInfo() + " version=" + provider.getVersionStr());
    }
}
