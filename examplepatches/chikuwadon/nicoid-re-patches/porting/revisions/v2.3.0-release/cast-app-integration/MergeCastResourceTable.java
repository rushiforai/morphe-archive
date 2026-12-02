import com.reandroid.arsc.chunk.PackageBlock;
import com.reandroid.arsc.chunk.TableBlock;
import com.reandroid.arsc.model.ResourceEntry;
import com.reandroid.arsc.value.Entry;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Merge only donor entries whose IDs are unoccupied in the baseline resource table. */
public final class MergeCastResourceTable {
    private MergeCastResourceTable() {}

    public static void main(String[] args) throws Exception {
        Path baseFile = Path.of(args[0]);
        Path donorFile = Path.of(args[1]);
        Path oldIds = Path.of(args[2]);
        Path output = Path.of(args[3]);
        try (InputStream base = Files.newInputStream(baseFile);
             InputStream incoming = Files.newInputStream(donorFile)) {
            TableBlock merged = TableBlock.load(base);
            TableBlock donor = TableBlock.load(incoming);
            if (!merged.pickOne().getName().equals(donor.pickOne().getName()) ||
                    merged.pickOne().getId() != donor.pickOne().getId()) {
                throw new IllegalArgumentException("Resource packages differ");
            }
            PackageBlock target = merged.pickOne();
            int added = 0;
            for (String line : Files.readAllLines(oldIds)) {
                String[] parts = line.split(" = ", 2);
                int id = Integer.decode(parts[1]);
                ResourceEntry entry = donor.getResource(id);
                if (entry == null || entry.isEmpty()) {
                    throw new IllegalArgumentException("Donor lacks " + line);
                }
                ResourceEntry prior = merged.getResource(id);
                if (prior != null && !prior.isEmpty()) {
                    throw new IllegalArgumentException("Resource ID occupied: " + line);
                }
                String resource = entry.getPackageName() + ":" + entry.getType() + "/" + entry.getName();
                if (!parts[0].equals(resource)) {
                    throw new IllegalArgumentException("Resource ID collision: " + line + ", donor " + resource);
                }
                int type = (id >>> 16) & 255;
                int ordinal = id & 65535;
                target.getOrCreateTypeString(type, entry.getType());
                for (Entry variant : entry) {
                    if (variant.isNull()) continue;
                    Entry result = target.getOrCreateEntry(type, ordinal, variant.getResConfig());
                    result.merge(variant);
                    result.setName(entry.getName());
                    if (variant.getSpecFlag() != null) {
                        result.getOrCreateSpecFlag().set(variant.getSpecFlag().get());
                    }
                }
                added++;
            }
            merged.refreshFull();
            Files.write(output, merged.getBytes());
            System.out.println("Merged " + added + " new resource definitions");
        }
    }
}
