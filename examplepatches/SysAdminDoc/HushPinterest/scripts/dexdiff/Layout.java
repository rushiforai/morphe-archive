package dexdiff;

import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Every instruction of a body with its code-unit address, and where the body ends. */
final class Layout {
    final List<Instruction> instructions = new ArrayList<>();
    final List<Integer> addresses = new ArrayList<>();
    final Map<Integer, Instruction> byAddress = new HashMap<>();
    int size;

    Layout(MethodImplementation impl) {
        int address = 0;
        for (Instruction i : impl.getInstructions()) {
            instructions.add(i);
            addresses.add(address);
            byAddress.put(address, i);
            address += i.getCodeUnits();
        }
        size = address;
    }

    boolean isStart(int address) {
        return byAddress.containsKey(address);
    }
}
