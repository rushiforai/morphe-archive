package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.iface.Method;

import java.util.List;

final class Contract {
    final String kind;
    final String callee;
    final String target;
    /** For a next-call rule, the call that has to come just before; null for the others. */
    final String after;
    /** For a sole-call rule, the call the callee stands in for; null for the others. */
    final String replaced;
    /** start-call, next-call, sole-call and once-call: the strings its method loads, every one of them. */
    final List<String> strings;
    /** The same rules: whether its method is static, or null when the rule doesn't say. */
    final Boolean isStatic;
    /** The same rules: its method's descriptor, "*" for any run of characters, or null. */
    final String shape;

    Contract(String kind, String callee, String target) {
        this(kind, callee, target, null, null, List.of(), null, null);
    }

    Contract(String kind, String callee, String target, String after, String replaced, List<String> strings,
            Boolean isStatic, String shape) {
        this.kind = kind;
        this.callee = callee;
        this.target = target;
        this.after = after;
        this.replaced = replaced;
        this.strings = strings;
        this.isStatic = isStatic;
        this.shape = shape;
    }

    /** Whether this rule picks its method by strings and a shape: start-call, next-call, sole-call and once-call. */
    boolean picks() {
        return kind.equals("start-call") || kind.equals("next-call") || kind.equals("sole-call")
                || kind.equals("once-call");
    }

    /** How a rule that picks its method reads in the contract file, from its kind on. */
    String rule() {
        StringBuilder b = new StringBuilder(kind).append(' ').append(callee);
        if (after != null) b.append(" after ").append(after);
        if (replaced != null) b.append(" replacing ").append(replaced);
        if (shape != null) {
            b.append(" in ");
            if (isStatic != null) b.append(isStatic ? "static " : "instance ");
            b.append(shape);
        }
        return b.append(" holding ").append(String.join(" ", strings)).toString();
    }

    /** Whether [m] has this rule's shape: its static flag and its descriptor. */
    boolean hasShape(Method m) {
        if (isStatic != null && AccessFlags.STATIC.isSet(m.getAccessFlags()) != isStatic) return false;
        if (shape == null) return true;
        StringBuilder descriptor = new StringBuilder("(");
        for (CharSequence p : m.getParameterTypes()) descriptor.append(p);
        descriptor.append(')').append(m.getReturnType());
        String[] pieces = shape.split("\\*", -1);
        StringBuilder pattern = new StringBuilder();
        for (int k = 0; k < pieces.length; k++) {
            if (k > 0) pattern.append(".*");
            pattern.append(java.util.regex.Pattern.quote(pieces[k]));
        }
        return descriptor.toString().matches(pattern.toString());
    }
}
