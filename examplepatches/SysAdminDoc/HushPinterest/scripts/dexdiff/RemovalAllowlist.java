package dexdiff;

import java.util.Set;
import java.util.TreeSet;

final class RemovalAllowlist {
    final Set<String> methods = new TreeSet<>();
    final Set<String> dexEntries = new TreeSet<>();
}
