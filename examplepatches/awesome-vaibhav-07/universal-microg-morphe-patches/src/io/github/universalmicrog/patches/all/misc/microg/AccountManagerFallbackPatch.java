package io.github.universalmicrog.patches.all.misc.microg;

import app.morphe.patcher.patch.PatchFunctionsKt;
import app.morphe.patcher.util.BytecodeUtilsKt;
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.BuilderInstruction;
import com.android.tools.smali.dexlib2.builder.Label;
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public final class AccountManagerFallbackPatch {
    private static final String DEFAULT_INSTALLER = "com.android.vending";
    private static final int PACKAGE_SOURCE_STORE = 2;

    private static final String PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;";
    private static final String INSTALL_SOURCE_INFO = "Landroid/content/pm/InstallSourceInfo;";
    private static final String SESSION_INFO = "Landroid/content/pm/PackageInstaller$SessionInfo;";

    private static final Set<String> INSTALL_SOURCE_INFO_GETTERS = new HashSet<>(Arrays.asList(
            "getInitiatingPackageName",
            "getInstallingPackageName",
            "getOriginatingPackageName",
            "getUpdateOwnerPackageName"
    ));

    private static final Set<String> SESSION_INFO_GETTERS = new HashSet<>(Arrays.asList(
            "getInstallerPackageName",
            "getInstallInitiatingPackageName",
            "getInstallOriginatingPackageName"
    ));

    private AccountManagerFallbackPatch() {}

    public static void apply(final String vendorGroupId, final Logger logger) {
        final List<ClassDef> accountMgrTargets = new ArrayList<>();
        final List<ClassDef> gmsUtilTargets = new ArrayList<>();
        final List<ClassDef> installSourceTargets = new ArrayList<>();

        PatchFunctionsKt.classDefForEach(new Function1<ClassDef, Unit>() {
            @Override
            public Unit invoke(ClassDef classDef) {
                if (isGoogleAccountManager(classDef)) {
                    accountMgrTargets.add(classDef);
                }
                if (hasGmsAvailabilityMethod(classDef)) {
                    gmsUtilTargets.add(classDef);
                }
                if (hasInstallSourceTarget(classDef)) {
                    installSourceTargets.add(classDef);
                }
                return Unit.INSTANCE;
            }
        });

        int patchedMgr = 0;
        for (ClassDef classDef : accountMgrTargets) {
            MutableClass mutableClass = PatchFunctionsKt.mutableClassDefBy(classDef);
            for (Method method : ((ClassDef) mutableClass).getMethods()) {
                if (method instanceof MutableMethod && isGetAccountByNameMethod(method)) {
                    patchGetAccountByName((MutableMethod) method, vendorGroupId);
                    patchedMgr++;
                }
            }
        }
        if (patchedMgr > 0 && logger != null) {
            logger.info("Patched " + patchedMgr + " GoogleAccountManager.getAccountByName() fallback(s) for " + vendorGroupId + ".");
        }

        int patchedGms = 0;
        for (ClassDef classDef : gmsUtilTargets) {
            MutableClass mutableClass = PatchFunctionsKt.mutableClassDefBy(classDef);
            for (Method method : ((ClassDef) mutableClass).getMethods()) {
                if (method instanceof MutableMethod && isGmsAvailabilityMethod(method)) {
                    BytecodeUtilsKt.returnEarly((MutableMethod) method, 0);
                    patchedGms++;
                }
            }
        }
        if (patchedGms > 0 && logger != null) {
            logger.info("Stubbed " + patchedGms + " GooglePlayServicesUtilLight.isGooglePlayServicesAvailable() -> 0.");
        }
    }

    public static void patchInstallSource(final String installer, final Logger logger) {
        final List<ClassDef> installSourceTargets = new ArrayList<>();
        PatchFunctionsKt.classDefForEach(new Function1<ClassDef, Unit>() {
            @Override
            public Unit invoke(ClassDef classDef) {
                if (hasInstallSourceTarget(classDef)) {
                    installSourceTargets.add(classDef);
                }
                return Unit.INSTANCE;
            }
        });
        int patchedInstallSource = 0;
        for (ClassDef classDef : installSourceTargets) {
            MutableClass mutableClass = PatchFunctionsKt.mutableClassDefBy(classDef);
            for (Method method : ((ClassDef) mutableClass).getMethods()) {
                if (method instanceof MutableMethod && hasInstallSourceTarget(method)) {
                    patchedInstallSource += patchInstallSourceMethod((MutableMethod) method, installer);
                }
            }
        }
        if (patchedInstallSource > 0 && logger != null) {
            logger.info("Spoofed " + patchedInstallSource + " install source call site(s) -> " + installer + ".");
        }
    }

    private static boolean hasInstallSourceTarget(ClassDef classDef) {
        for (Method method : classDef.getMethods()) {
            if (hasInstallSourceTarget(method)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasInstallSourceTarget(Method method) {
        MethodImplementation impl = method.getImplementation();
        if (impl == null) {
            return false;
        }
        for (Instruction insn : impl.getInstructions()) {
            if (isInstallSourceTarget(insn)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInstallSourceTarget(Instruction insn) {
        Opcode op = insn.getOpcode();
        if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE) {
            return false;
        }
        if (!(insn instanceof ReferenceInstruction)) {
            return false;
        }
        Object ref = ((ReferenceInstruction) insn).getReference();
        if (!(ref instanceof MethodReference)) {
            return false;
        }
        MethodReference mr = (MethodReference) ref;
        return isInstallerGetter(mr) || isPackageSourceGetter(mr);
    }

    private static boolean isInstallerGetter(MethodReference mr) {
        String def = mr.getDefiningClass();
        String name = mr.getName();
        List<? extends CharSequence> params = mr.getParameterTypes();
        String ret = mr.getReturnType();
        if (PACKAGE_MANAGER.equals(def)
                && "getInstallerPackageName".equals(name)
                && params != null && params.size() == 1
                && "Ljava/lang/String;".equals(params.get(0).toString())
                && "Ljava/lang/String;".equals(ret)) {
            return true;
        }
        if (INSTALL_SOURCE_INFO.equals(def)
                && INSTALL_SOURCE_INFO_GETTERS.contains(name)
                && (params == null || params.isEmpty())
                && "Ljava/lang/String;".equals(ret)) {
            return true;
        }
        return SESSION_INFO.equals(def)
                && SESSION_INFO_GETTERS.contains(name)
                && (params == null || params.isEmpty())
                && "Ljava/lang/String;".equals(ret);
    }

    private static boolean isPackageSourceGetter(MethodReference mr) {
        List<? extends CharSequence> params = mr.getParameterTypes();
        return INSTALL_SOURCE_INFO.equals(mr.getDefiningClass())
                && "getPackageSource".equals(mr.getName())
                && (params == null || params.isEmpty())
                && "I".equals(mr.getReturnType());
    }

    private static int patchInstallSourceMethod(MutableMethod method, String installer) {
        MethodImplementation rawImpl = ((Method) method).getImplementation();
        if (!(rawImpl instanceof MutableMethodImplementation)) {
            return 0;
        }
        MutableMethodImplementation impl = (MutableMethodImplementation) rawImpl;
        List<BuilderInstruction> insns = impl.getInstructions();
        int count = 0;
        for (int i = 0; i + 1 < insns.size(); i++) {
            BuilderInstruction insn = insns.get(i);
            if (!isInstallSourceTarget(insn)) {
                continue;
            }
            BuilderInstruction next = insns.get(i + 1);
            if (!(next instanceof OneRegisterInstruction)) {
                continue;
            }
            MethodReference mr = (MethodReference) ((ReferenceInstruction) insn).getReference();
            boolean isIntReturn = isPackageSourceGetter(mr);
            Opcode expectedMove = isIntReturn ? Opcode.MOVE_RESULT : Opcode.MOVE_RESULT_OBJECT;
            if (next.getOpcode() != expectedMove) {
                continue;
            }
            int reg = ((OneRegisterInstruction) next).getRegisterA();
            if (reg > 15 && isIntReturn) {
                continue;
            }
            if (isIntReturn) {
                impl.replaceInstruction(i + 1, new BuilderInstruction11n(Opcode.CONST_4, reg, PACKAGE_SOURCE_STORE));
            } else {
                impl.replaceInstruction(i + 1, new BuilderInstruction21c(
                        Opcode.CONST_STRING, reg, new ImmutableStringReference(installer)));
            }
            count++;
        }
        return count;
    }

    private static boolean hasGmsAvailabilityMethod(ClassDef classDef) {
        for (Method method : classDef.getMethods()) {
            if (isGmsAvailabilityMethod(method)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isGmsAvailabilityMethod(Method method) {
        List<? extends CharSequence> params = method.getParameterTypes();
        if (params == null || params.size() != 2) {
            return false;
        }
        if (!"Landroid/content/Context;".equals(params.get(0).toString())
                || !"I".equals(params.get(1).toString())
                || !"I".equals(method.getReturnType())) {
            return false;
        }
        MethodImplementation impl = method.getImplementation();
        if (impl == null) {
            return false;
        }
        boolean hasTag = false;
        boolean hasOutOfDate = false;
        for (Instruction insn : impl.getInstructions()) {
            if (insn instanceof ReferenceInstruction) {
                Object ref = ((ReferenceInstruction) insn).getReference();
                if (ref instanceof StringReference) {
                    String s = ((StringReference) ref).getString();
                    if ("GooglePlayServicesUtil".equals(s)) {
                        hasTag = true;
                    } else if ("Google Play services out of date for ".equals(s)) {
                        hasOutOfDate = true;
                    }
                    if (hasTag && hasOutOfDate) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isGoogleAccountManager(ClassDef classDef) {
        boolean hasGetAccounts = false;
        boolean hasGetAccountByName = false;
        for (Method method : classDef.getMethods()) {
            if (isGetAccountsMethod(method)) {
                hasGetAccounts = true;
            } else if (isGetAccountByNameMethod(method)) {
                hasGetAccountByName = true;
            }
            if (hasGetAccounts && hasGetAccountByName) {
                return true;
            }
        }
        return false;
    }

    private static boolean isGetAccountsMethod(Method method) {
        List<? extends CharSequence> params = method.getParameterTypes();
        if (params == null || !params.isEmpty()) {
            return false;
        }
        if (!"[Landroid/accounts/Account;".equals(method.getReturnType())) {
            return false;
        }
        MethodImplementation impl = method.getImplementation();
        if (impl == null) {
            return false;
        }
        for (Instruction insn : impl.getInstructions()) {
            if (insn instanceof ReferenceInstruction) {
                Object ref = ((ReferenceInstruction) insn).getReference();
                if (ref instanceof MethodReference) {
                    MethodReference mr = (MethodReference) ref;
                    if ("Landroid/accounts/AccountManager;".equals(mr.getDefiningClass())
                            && "getAccountsByType".equals(mr.getName())
                            && "[Landroid/accounts/Account;".equals(mr.getReturnType())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isGetAccountByNameMethod(Method method) {
        List<? extends CharSequence> params = method.getParameterTypes();
        if (params == null || params.size() != 1 || !"Ljava/lang/String;".equals(params.get(0).toString())) {
            return false;
        }
        if (!"Landroid/accounts/Account;".equals(method.getReturnType())) {
            return false;
        }
        MethodImplementation impl = method.getImplementation();
        if (impl == null) {
            return false;
        }
        int regs = impl.getRegisterCount();
        if (regs < 4 || regs > 16) {
            return false;
        }
        List<Instruction> insns = new ArrayList<>();
        for (Instruction insn : impl.getInstructions()) {
            insns.add(insn);
        }
        if (insns.size() < 4) {
            return false;
        }
        Instruction secondLast = insns.get(insns.size() - 2);
        Instruction last = insns.get(insns.size() - 1);
        return secondLast.getOpcode() == Opcode.CONST_4
                && secondLast instanceof NarrowLiteralInstruction
                && ((NarrowLiteralInstruction) secondLast).getNarrowLiteral() == 0
                && last.getOpcode() == Opcode.RETURN_OBJECT;
    }

    private static void patchGetAccountByName(MutableMethod method, String vendorGroupId) {
        MethodImplementation rawImpl = ((Method) method).getImplementation();
        if (!(rawImpl instanceof MutableMethodImplementation)) {
            return;
        }
        MutableMethodImplementation impl = (MutableMethodImplementation) rawImpl;
        List<BuilderInstruction> insns = impl.getInstructions();
        int lastIdx = insns.size() - 2;
        int regR = ((OneRegisterInstruction) insns.get(lastIdx)).getRegisterA();
        int p1Reg = impl.getRegisterCount() - 1;

        impl.addInstruction(lastIdx + 1, new BuilderInstruction11n(Opcode.CONST_4, regR, 0));
        Label retNullLabel = impl.newLabelForIndex(lastIdx + 1);
        impl.replaceInstruction(lastIdx, new BuilderInstruction21t(Opcode.IF_EQZ, p1Reg, retNullLabel));

        impl.addInstruction(lastIdx + 1, new BuilderInstruction35c(
                Opcode.INVOKE_VIRTUAL, 1, p1Reg, 0, 0, 0, 0,
                new ImmutableMethodReference("Ljava/lang/String;", "isEmpty", Collections.<CharSequence>emptyList(), "Z")));
        impl.addInstruction(lastIdx + 2, new BuilderInstruction11x(Opcode.MOVE_RESULT, 0));
        impl.addInstruction(lastIdx + 3, new BuilderInstruction21t(Opcode.IF_NEZ, 0, retNullLabel));
        impl.addInstruction(lastIdx + 4, new BuilderInstruction21c(
                Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference("Landroid/accounts/Account;")));
        impl.addInstruction(lastIdx + 5, new BuilderInstruction21c(
                Opcode.CONST_STRING, 1, new ImmutableStringReference(vendorGroupId)));
        impl.addInstruction(lastIdx + 6, new BuilderInstruction35c(
                Opcode.INVOKE_DIRECT, 3, 0, p1Reg, 1, 0, 0,
                new ImmutableMethodReference("Landroid/accounts/Account;", "<init>", Arrays.<CharSequence>asList("Ljava/lang/String;", "Ljava/lang/String;"), "V")));
        impl.addInstruction(lastIdx + 7, new BuilderInstruction11x(Opcode.RETURN_OBJECT, 0));
    }
}
