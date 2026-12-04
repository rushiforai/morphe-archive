import java.time.LocalDateTime;
import java.time.ZoneOffset;

/** Parser and UTC interpretation used by Morphe's ReleaseAsset serializer. */
public class MorpheTimestampContract {
    public static void main(String[] args) {
        System.out.println(LocalDateTime.parse(args[0]).toInstant(ZoneOffset.UTC).toEpochMilli());
    }
}
