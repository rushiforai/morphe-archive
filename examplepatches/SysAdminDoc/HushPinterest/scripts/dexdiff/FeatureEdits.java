package dexdiff;

import com.android.tools.smali.dexlib2.iface.instruction.Instruction;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class FeatureEdits {
    final Set<Integer> removed = new HashSet<>();
    final Map<Integer, Instruction> replacements = new HashMap<>();
}
