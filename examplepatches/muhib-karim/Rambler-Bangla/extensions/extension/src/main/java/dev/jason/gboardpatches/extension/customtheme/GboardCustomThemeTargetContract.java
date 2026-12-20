package dev.jason.gboardpatches.extension.customtheme;

import android.content.*;
import android.os.Bundle;
import java.io.File;
import java.lang.reflect.*;
import dev.jason.gboardpatches.extension.core.GboardReflect;

/** Runtime access to the reviewed, generated Gboard target contract. */
final class GboardCustomThemeTargetContract {
    private GboardCustomThemeTargetContract() {}

    static Object peerFromFragment(Object fragment) throws ReflectiveOperationException {
        return readField(fragment, GboardCustomThemeVersionBindings.RESULT_CLASS,
                GboardCustomThemeVersionBindings.FRAGMENT_PEER_FIELD);
    }

    static Object contextFromPeer(Object peer) throws ReflectiveOperationException {
        return readField(peer, GboardCustomThemeVersionBindings.PEER_CLASS,
                GboardCustomThemeVersionBindings.PEER_CONTEXT_FIELD);
    }

    static void invokeStockPlus(Object plusItem, Object peer, Object adapter, int position)
            throws ReflectiveOperationException {
        ClassLoader loader = plusItem.getClass().getClassLoader();
        Class<?> plusClass = targetClass(loader, GboardCustomThemeVersionBindings.PLUS_CLASS);
        Class<?> peerClass = targetClass(loader, GboardCustomThemeVersionBindings.PEER_CLASS);
        Class<?> adapterClass = targetClass(loader, GboardCustomThemeVersionBindings.ADAPTER_CLASS);
        requireInstance(plusItem, plusClass);
        requireInstance(peer, peerClass);
        requireInstance(adapter, adapterClass);
        requireMethod(plusClass, GboardCustomThemeVersionBindings.PLUS_METHOD, peerClass, adapterClass, Integer.TYPE)
                .invoke(plusItem, peer, adapter, position);
    }

    static void deliverImportedTheme(Object peer, Intent result) throws ReflectiveOperationException {
        Class<?> peerClass = targetClass(peer.getClass().getClassLoader(), GboardCustomThemeVersionBindings.PEER_CLASS);
        requireInstance(peer, peerClass);
        requireMethod(peerClass, GboardCustomThemeVersionBindings.PEER_RESULT_METHOD, Intent.class).invoke(peer, result);
    }

    static void launchActivityForResult(Object peer, Intent intent, int requestCode, Bundle options)
            throws ReflectiveOperationException {
        Object launcher = readField(peer, GboardCustomThemeVersionBindings.PEER_CLASS,
                GboardCustomThemeVersionBindings.PEER_LAUNCHER_FIELD);
        Class<?> launcherClass = targetClass(peer.getClass().getClassLoader(),
                GboardCustomThemeVersionBindings.LAUNCHER_CLASS);
        requireInstance(launcher, launcherClass);
        requireMethod(launcherClass, GboardCustomThemeVersionBindings.LAUNCHER_METHOD,
                Intent.class, Integer.TYPE, Bundle.class).invoke(launcher, intent, requestCode, options);
    }

    static boolean validateThemeArchive(Context context, File archive) throws ReflectiveOperationException {
        Class<?> validatorClass = targetClass(context.getClassLoader(),
                GboardCustomThemeVersionBindings.VALIDATOR_CLASS);
        Method method = requireMethod(validatorClass, GboardCustomThemeVersionBindings.VALIDATOR_METHOD, File.class);
        if (!Modifier.isStatic(method.getModifiers()) || method.getReturnType() != Boolean.TYPE) {
            throw new NoSuchMethodException("Theme validator shape mismatch");
        }
        return Boolean.TRUE.equals(method.invoke(null, archive));
    }

    private static Object readField(Object receiver, String ownerName, String fieldName)
            throws ReflectiveOperationException {
        Class<?> owner = targetClass(receiver.getClass().getClassLoader(), ownerName);
        requireInstance(receiver, owner);
        Field field = GboardReflect.findField(owner, fieldName);
        if (field == null) throw new NoSuchFieldException(fieldName);
        return field.get(receiver);
    }

    private static Method requireMethod(Class<?> owner, String name, Class<?>... params)
            throws NoSuchMethodException {
        Method method = GboardReflect.findMethod(owner, name, params);
        if (method == null) throw new NoSuchMethodException(name);
        return method;
    }

    private static Class<?> targetClass(ClassLoader loader, String name) throws ClassNotFoundException {
        Class<?> resolved = GboardReflect.classOrNull(name, loader);
        if (resolved == null) throw new ClassNotFoundException(name);
        return resolved;
    }

    private static void requireInstance(Object value, Class<?> expected) {
        if (value == null || !expected.isInstance(value)) {
            throw new IllegalArgumentException("Gboard target contract instance mismatch: " + expected.getName());
        }
    }
}
