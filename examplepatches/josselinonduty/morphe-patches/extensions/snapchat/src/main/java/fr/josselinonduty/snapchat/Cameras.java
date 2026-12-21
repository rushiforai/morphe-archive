package fr.josselinonduty.snapchat;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;

import java.util.ArrayList;
import java.util.List;

/** Hides disabled cameras from Snapchat and picks the one it starts with. */
public final class Cameras {
    private Cameras() {}

    static final String FRONT = "camera_front";
    static final String BACK = "camera_back";
    static final String DEFAULT = "default_camera";

    static final String FRONT_FACING = "FRONT_FACING";
    static final String BACK_FACING = "BACK_FACING";

    /** Set once Snapchat saves a camera: from then on it remembers its own. */
    private static volatile boolean started;

    static boolean enabled(String facing) {
        return Features.isOn(FRONT_FACING.equals(facing) ? FRONT : BACK);
    }

    private static Object constant(Object facing, String name) {
        for (Object value : ((Enum<?>) facing).getDeclaringClass().getEnumConstants()) {
            if (((Enum<?>) value).name().equals(name)) return value;
        }
        return facing;
    }

    public static String[] ids(CameraManager manager) throws CameraAccessException {
        String[] ids = manager.getCameraIdList();
        List<String> kept = new ArrayList<>();
        for (String id : ids) {
            Integer facing = null;
            try {
                facing = manager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING);
            } catch (CameraAccessException | RuntimeException ignored) {
            }
            boolean hidden = facing != null
                    && (facing == CameraCharacteristics.LENS_FACING_FRONT && !enabled(FRONT_FACING)
                    || facing == CameraCharacteristics.LENS_FACING_BACK && !enabled(BACK_FACING));
            if (!hidden) kept.add(id);
        }
        return kept.toArray(new String[0]);
    }

    public static Object allowed(Object facing) {
        if (!(facing instanceof Enum)) return facing;
        String name = ((Enum<?>) facing).name();
        if (name.equals(FRONT_FACING) && !enabled(name) && enabled(BACK_FACING)) {
            return constant(facing, BACK_FACING);
        }
        if (name.equals(BACK_FACING) && !enabled(name) && enabled(FRONT_FACING)) {
            return constant(facing, FRONT_FACING);
        }
        return facing;
    }

    public static Object preferred(Object facing) {
        Context context = Features.app();
        if (!started && context != null && facing instanceof Enum) {
            String chosen = Features.prefs(context).getString(DEFAULT, null);
            String name = ((Enum<?>) facing).name();
            if (chosen != null && (name.equals(FRONT_FACING) || name.equals(BACK_FACING))) {
                return allowed(constant(facing, chosen));
            }
        }
        return allowed(facing);
    }

    public static void saved() {
        started = true;
    }
}
