package dev.jason.gboardpatches.extension.hidelongpressaccents;

import java.lang.reflect.*;
import java.util.*;

public final class GboardHideLongPressAccentsBinding {
    private static final String ACTION_DEF_CLASS = "com.google.android.libraries.inputmethod.metadata.ActionDef";
    private static final int SOFT_KEY_PARAM_COUNT = 10, SOFT_KEY_ACTIONS_PARAM_INDEX = 3;
    private static final int ACTION_PARAM_COUNT = 14, ACTION_TYPE_IDX = 0, ACTION_KEY_DATAS_IDX = 1, ACTION_POPUP_LABELS_IDX = 11, ACTION_POPUP_ICONS_IDX = 12;
    private static final int[] ACTION_BOOLEAN_INDICES = {2, 3, 5, 6, 7, 13};

    private final Class<?> softKeyDefClass, actionDefClass;
    private final Constructor<?> softKeyConstructor, actionConstructor;
    private final Field[] softKeyFields, actionFields;
    private final Field softKeyActionDefsField, actionTypeField, actionKeyDatasField, actionPopupLabelsField, actionPopupIconsField, entryPayloadField;
    private final Method immutableListCopyOf;
    private final Object pressActionType, longPressActionType;

    private GboardHideLongPressAccentsBinding(Class<?> softKeyDefClass) throws ReflectiveOperationException {
        this.softKeyDefClass = softKeyDefClass;
        softKeyConstructor = resolveSoftKeyConstructor(softKeyDefClass);
        Class<?>[] skParams = softKeyConstructor.getParameterTypes();
        Class<?> composeType = skParams[0], listType = skParams[SOFT_KEY_ACTIONS_PARAM_INDEX];
        immutableListCopyOf = resolveImmutableListCopyOf(listType);
        softKeyFields = resolveSoftKeyFields(softKeyDefClass, softKeyConstructor, composeType);
        softKeyActionDefsField = softKeyFields[SOFT_KEY_ACTIONS_PARAM_INDEX];
        actionDefClass = resolveActionDefClass(softKeyDefClass, listType);
        actionConstructor = findActionConstructorOrNull(actionDefClass, listType);
        if (actionConstructor == null) throw new NoSuchMethodException("ActionDef primary constructor missing in " + actionDefClass.getName());
        actionConstructor.setAccessible(true);
        Class<?> actionTypeClass = actionConstructor.getParameterTypes()[ACTION_TYPE_IDX];
        pressActionType = enumValue(actionTypeClass, "PRESS"); longPressActionType = enumValue(actionTypeClass, "LONG_PRESS");
        actionFields = resolveActionFields(actionDefClass, actionConstructor, longPressActionType);
        actionTypeField = actionFields[ACTION_TYPE_IDX]; actionKeyDatasField = actionFields[ACTION_KEY_DATAS_IDX];
        actionPopupLabelsField = actionFields[ACTION_POPUP_LABELS_IDX]; actionPopupIconsField = actionFields[ACTION_POPUP_ICONS_IDX];
        entryPayloadField = uniqueField(resolveEntryType(actionDefClass), "entry payload", false, f -> f.getType() == Object.class);
    }

    public static GboardHideLongPressAccentsBinding resolve(Class<?> cls) throws ReflectiveOperationException { return new GboardHideLongPressAccentsBinding(cls); }
    public Class<?> softKeyDefClass() { return softKeyDefClass; }
    public Object filterAccents(Object metadata) throws ReflectiveOperationException { return filterAccents(metadata, Collections.emptySet()); }

    public Object filterAccents(Object metadata, Set<String> keptKeys) throws ReflectiveOperationException {
        if (metadata == null || !softKeyDefClass.isInstance(metadata)) return metadata;
        if (!(softKeyActionDefsField.get(metadata) instanceof List<?> actions) || actions.isEmpty()) return metadata;
        Object pressAction = null, longPressAction = null; int longPressIndex = -1;
        for (int i = 0; i < actions.size(); i++) {
            Object a = actions.get(i); if (a == null || !actionDefClass.isInstance(a)) continue;
            Object t = actionTypeField.get(a);
            if (t == pressActionType && pressAction == null) pressAction = a;
            else if (t == longPressActionType && longPressAction == null) { longPressAction = a; longPressIndex = i; }
        }
        if (pressAction == null || longPressAction == null) return metadata;
        if (!(actionKeyDatasField.get(pressAction) instanceof List<?> pressEntries) || pressEntries.isEmpty()) return metadata;
        Object firstEntry = pressEntries.get(0);
        if (!GboardHideLongPressAccentsPolicy.isLatinLetterKey(firstEntry == null ? null : entryPayloadField.get(firstEntry))) return metadata;
        if (!(actionKeyDatasField.get(longPressAction) instanceof List<?> entries) || entries.isEmpty()) return metadata;

        List<Integer> keptIndices = new ArrayList<>(entries.size());
        for (int i = 0; i < entries.size(); i++) {
            Object entry = entries.get(i);
            if (!GboardHideLongPressAccentsPolicy.shouldHideVariant(entry == null ? null : entryPayloadField.get(entry), keptKeys)) keptIndices.add(i);
        }
        if (keptIndices.size() == entries.size()) return metadata;
        List<Object> rebuiltActions = new ArrayList<>(actions.size());
        for (int i = 0; i < actions.size(); i++) {
            if (i != longPressIndex) rebuiltActions.add(actions.get(i));
            else if (!keptIndices.isEmpty()) rebuiltActions.add(rebuildFilteredAction(longPressAction, entries, keptIndices));
        }
        Object[] args = new Object[SOFT_KEY_PARAM_COUNT];
        for (int i = 0; i < SOFT_KEY_PARAM_COUNT; i++) args[i] = i == SOFT_KEY_ACTIONS_PARAM_INDEX ? toImmutableList(rebuiltActions) : softKeyFields[i].get(metadata);
        Object rebuilt = softKeyConstructor.newInstance(args);
        return softKeyDefClass.isInstance(rebuilt) ? rebuilt : metadata;
    }

    private Object rebuildFilteredAction(Object originalAction, List<?> originalEntries, List<Integer> keptIndices) throws ReflectiveOperationException {
        int keptCount = keptIndices.size();
        List<Object> keptEntries = new ArrayList<>(keptCount);
        for (int idx : keptIndices) keptEntries.add(originalEntries.get(idx));
        Object rawLabels = actionPopupLabelsField.get(originalAction), rebuiltLabels = rawLabels;
        if (rawLabels instanceof List<?> origLabels && !origLabels.isEmpty()) {
            List<Object> keptLabels = new ArrayList<>(keptCount); boolean shared = origLabels.size() == 1 && originalEntries.size() > 1;
            for (int idx : keptIndices) keptLabels.add(shared ? origLabels.get(0) : (idx < origLabels.size() ? origLabels.get(idx) : ""));
            rebuiltLabels = toImmutableList(keptLabels);
        }
        int[] origIcons = (int[]) actionPopupIconsField.get(originalAction), rebuiltIcons = new int[keptCount];
        if (origIcons != null && origIcons.length > 0) {
            boolean shared = origIcons.length == 1 && originalEntries.size() > 1;
            for (int i = 0; i < keptCount; i++) {
                int src = keptIndices.get(i);
                if (shared) rebuiltIcons[i] = origIcons[0]; else if (src < origIcons.length) rebuiltIcons[i] = origIcons[src];
            }
        }
        Object[] args = new Object[ACTION_PARAM_COUNT];
        for (int i = 0; i < ACTION_PARAM_COUNT; i++) {
            args[i] = i == ACTION_KEY_DATAS_IDX ? toImmutableList(keptEntries)
                    : i == ACTION_POPUP_LABELS_IDX ? rebuiltLabels : i == ACTION_POPUP_ICONS_IDX ? rebuiltIcons : actionFields[i].get(originalAction);
        }
        return actionConstructor.newInstance(args);
    }

    private Object toImmutableList(Collection<?> items) throws ReflectiveOperationException { return immutableListCopyOf.invoke(null, items); }

    private static Constructor<?> resolveSoftKeyConstructor(Class<?> cls) throws ReflectiveOperationException {
        Constructor<?> found = null;
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            if (c.isSynthetic()) continue; Class<?>[] p = c.getParameterTypes();
            if (p.length == SOFT_KEY_PARAM_COUNT && !p[0].isPrimitive() && !p[0].isArray() && p[0] != String.class
                    && p[1] == int.class && p[2] == int.class && List.class.isAssignableFrom(p[3])
                    && p[4] == p[3] && p[5] == int[].class && p[6] == p[3] && p[7] == int[].class && p[8] == String.class && p[9] == String.class) {
                if (found != null) throw new NoSuchMethodException("Ambiguous SoftKeyDef primary constructor"); found = c;
            }
        }
        if (found == null) throw new NoSuchMethodException("SoftKeyDef primary constructor missing");
        found.setAccessible(true); return found;
    }

    private static Method resolveImmutableListCopyOf(Class<?> listClass) throws ReflectiveOperationException {
        Method found = null;
        for (Method m : listClass.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) && Modifier.isPublic(m.getModifiers()) && m.getReturnType() == listClass
                    && m.getParameterCount() == 1 && m.getParameterTypes()[0] == Collection.class) {
                if (found != null) throw new NoSuchMethodException("Ambiguous ImmutableList copyOf(Collection)"); found = m;
            }
        }
        if (found == null) throw new NoSuchMethodException("ImmutableList copyOf(Collection) missing in " + listClass.getName());
        found.setAccessible(true); return found;
    }

    private Field[] resolveSoftKeyFields(Class<?> cls, Constructor<?> ctor, Class<?> composeType) throws ReflectiveOperationException {
        Object composeProbe = uniqueField(cls, "SoftKeyDef$Compose constant", true, f -> f.getType() == composeType).get(null);
        if (composeProbe == null) throw new IllegalStateException("SoftKeyDef$Compose constant is null");
        Object[] args = {composeProbe, 0x1101, 0x2202, toImmutableList(Collections.singletonList(new Object())),
                toImmutableList(Collections.singletonList(new Object())), new int[] {0x3311},
                toImmutableList(Collections.singletonList(new Object())), new int[] {0x4422}, new String("probe_m"), new String("probe_n")};
        Object probe = ctor.newInstance(args);
        String[] roles = {"compose", "keyId", "layoutId", "actionDefs", "labels", "labelLocations", "icons", "iconLocations", "contentDescription", "additionalDescription"};
        Field[] mapped = new Field[SOFT_KEY_PARAM_COUNT];
        for (int i = 0; i < SOFT_KEY_PARAM_COUNT; i++) {
            final int idx = i; final boolean isInt = i == 1 || i == 2;
            mapped[i] = uniqueField(cls, roles[i], false, f -> isInt ? f.getType() == int.class && f.getInt(probe) == (Integer) args[idx]
                    : (idx != 0 || f.getType() == composeType) && f.get(probe) == args[idx]);
        }
        requireAllDistinct(mapped, "SoftKeyDef"); return mapped;
    }

    private static Class<?> resolveActionDefClass(Class<?> cls, Class<?> listType) throws ReflectiveOperationException {
        Class<?> discovered = null;
        for (Method m : cls.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue; Class<?> r = m.getReturnType();
            if (r.isPrimitive() || r.isArray() || r == Object.class || r == String.class) continue;
            if (findActionConstructorOrNull(r, listType) != null) {
                if (discovered != null && discovered != r) throw new NoSuchMethodException("Ambiguous ActionDef type on " + cls.getName());
                discovered = r;
            }
        }
        return discovered != null ? discovered : Class.forName(ACTION_DEF_CLASS, false, cls.getClassLoader());
    }

    private static Constructor<?> findActionConstructorOrNull(Class<?> cls, Class<?> listType) throws NoSuchMethodException {
        Constructor<?> found = null;
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            if (c.isSynthetic()) continue; Class<?>[] p = c.getParameterTypes();
            if (p.length == ACTION_PARAM_COUNT && hasRequiredActionNames(p[0]) && p[1] == listType
                    && p[2] == boolean.class && p[3] == boolean.class && p[4] == int.class
                    && p[5] == boolean.class && p[6] == boolean.class && p[7] == boolean.class
                    && p[8] == int.class && p[9] == int.class && p[10] == String.class
                    && p[11] == listType && p[12] == int[].class && p[13] == boolean.class) {
                if (found != null) throw new NoSuchMethodException("Ambiguous ActionDef primary constructor"); found = c;
            }
        }
        return found;
    }

    private Field[] resolveActionFields(Class<?> cls, Constructor<?> ctor, Object actionTypeProbe) throws ReflectiveOperationException {
        Object[] baseArgs = {actionTypeProbe, toImmutableList(Collections.singletonList(new Object())),
                false, false, 0x1101, false, false, false, 0x2202, 0x3303, new String("probe_o"),
                toImmutableList(Collections.singletonList(new Object())), new int[] {0x4404}, false};
        Object baseProbe = ctor.newInstance(baseArgs);
        Field[] mapped = new Field[ACTION_PARAM_COUNT];
        int[] indices = {0, 1, 4, 8, 9, 10, 11, 12};
        String[] roles = {"actionType", "keyDatas", "popupLayoutId", "intParam8", "intParam9", "stringParam10", "popupLabels", "popupIcons"};
        for (int k = 0; k < indices.length; k++) {
            final int idx = indices[k]; final boolean isInt = idx == 4 || idx == 8 || idx == 9;
            mapped[idx] = uniqueField(cls, roles[k], false, f -> isInt ? f.getType() == int.class && f.getInt(baseProbe) == (Integer) baseArgs[idx]
                    : f.get(baseProbe) == baseArgs[idx]);
        }
        for (int b : ACTION_BOOLEAN_INDICES) {
            Object[] args = baseArgs.clone(); args[b] = Boolean.TRUE;
            Object boolProbe = ctor.newInstance(args);
            mapped[b] = uniqueField(cls, "boolParam" + b, false, f -> f.getType() == boolean.class && f.getBoolean(boolProbe));
        }
        requireAllDistinct(mapped, "ActionDef"); return mapped;
    }

    private static Class<?> resolveEntryType(Class<?> actionDefClass) throws ReflectiveOperationException {
        Class<?> found = null;
        for (Method m : actionDefClass.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) || m.getParameterCount() != 0) continue; Class<?> c = m.getReturnType();
            if (c.isPrimitive() || c.isArray() || c == String.class || !hasKeyDataConstructor(c)) continue;
            if (found != null && found != c) throw new NoSuchMethodException("Ambiguous ActionDef KeyData accessor"); found = c;
        }
        if (found == null) throw new NoSuchMethodException("ActionDef KeyData accessor missing");
        return found;
    }

    private static boolean hasKeyDataConstructor(Class<?> type) {
        int matches = 0;
        for (Constructor<?> c : type.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 4 && p[0] == int.class && p[1].isEnum() && p[2] == Object.class && p[3] == int.class) matches++;
        }
        return matches == 1;
    }

    private static boolean hasRequiredActionNames(Class<?> type) {
        if (!type.isEnum()) return false;
        Set<String> names = new HashSet<>();
        for (Object c : type.getEnumConstants()) names.add(((Enum<?>) c).name());
        return names.contains("PRESS") && names.contains("LONG_PRESS");
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object enumValue(Class<?> enumClass, String name) { return Enum.valueOf((Class<? extends Enum>) enumClass.asSubclass(Enum.class), name); }

    private static void requireAllDistinct(Field[] fields, String owner) throws NoSuchFieldException {
        Set<Field> seen = new HashSet<>();
        for (Field f : fields) if (f == null || !seen.add(f)) throw new NoSuchFieldException("Duplicate or missing mapped field in " + owner);
    }

    private interface FieldPredicate { boolean matches(Field field) throws ReflectiveOperationException; }

    private static Field uniqueField(Class<?> owner, String role, boolean isStatic, FieldPredicate predicate) throws ReflectiveOperationException {
        Field found = null;
        for (Field f : owner.getDeclaredFields()) {
            int mods = f.getModifiers();
            if (isStatic ? !Modifier.isStatic(mods) : (Modifier.isStatic(mods) || Modifier.isTransient(mods))) continue;
            f.setAccessible(true);
            if (!predicate.matches(f)) continue;
            if (found != null) throw new NoSuchFieldException("Hide accents " + role + " is ambiguous in " + owner.getName()
                    + (isStatic ? "" : ": " + found.getName() + ", " + f.getName()));
            found = f;
        }
        if (found == null) throw new NoSuchFieldException("Hide accents " + role + " missing in " + owner.getName());
        return found;
    }
}
