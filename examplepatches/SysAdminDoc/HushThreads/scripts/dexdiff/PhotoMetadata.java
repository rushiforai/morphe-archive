package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Contracts.*;
import static dexdiff.Flow.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Strip photo metadata. */
final class PhotoMetadata {
    /** Strip photo location and camera data: the extension's calls, and the strings and kept class its sites are found by. */
    static final String PHOTO_METADATA = "Lapp/morphe/extension/hushthreads/misc/PhotoMetadata;->";
    static final String UPLOAD_PATH = PHOTO_METADATA + "uploadPath(Ljava/lang/String;)Ljava/lang/String;";
    static final String PHOTO_LOCATION = PHOTO_METADATA + "photoLocation(Ljava/lang/Double;)Ljava/lang/Double;";
    static final String SKIPS_CAMERA_DATA = PHOTO_METADATA + "skipsCameraData()Z";
    static final String NO_FILE_PATH = "media file path null", PROVENANCE_FAILURE = "image_upload_provenance_serialization_failed",
            CAMERA_DATA_FAILURE = "Failed to read exif for shared photo", GPS_LATITUDE = "GPSLatitude";
    static final String EXIF_IMAGE_DATA = "Lcom/instagram/creation/photo/util/shared/ExifImageData;";

    /**
     * Where Strip photo location and camera data hooks, found as the patch finds it: the file
     * uploader throwing [NO_FILE_PATH] and the register of its first String; the image uploader
     * logging [PROVENANCE_FAILURE] and the register of the String it makes a file of; the camera
     * details reader logging [CAMERA_DATA_FAILURE]; and the Exif reader asking for [GPS_LATITUDE],
     * with its two stores of a coordinate into an [EXIF_IMAGE_DATA], by index, and the register each stores.
     */
    record PhotoSites(Method fileUploader, int filePath, Method imageUploader, int imagePath, Method cameraData,
            Method exifReader, Map<Integer, Integer> coordinates) {}

    static PhotoSites featurePhotoSites(Map<String, List<Method>> clean) {
        Method file = featureOne(featureHolders(clean, NO_FILE_PATH), "the file uploader throwing \"" + NO_FILE_PATH + "\",");
        int fileString = featureParams(file).indexOf(FEATURE_STRING);
        requireFeature(fileString >= 0, featureSig(file) + " takes no String");
        Method image = featureOne(featureHolders(clean, PROVENANCE_FAILURE), "the image uploader logging \"" + PROVENANCE_FAILURE + "\",");
        Method camera = featureOne(featureHolders(clean, CAMERA_DATA_FAILURE), "the camera details reader logging \"" + CAMERA_DATA_FAILURE + "\",");
        requireFeature(AccessFlags.STATIC.isSet(camera.getAccessFlags()) && camera.getReturnType().equals("Ljava/util/HashMap;")
                && !camera.getParameterTypes().isEmpty() && camera.getParameterTypes().get(0).toString().equals(FEATURE_STRING),
                featureSig(camera) + " isn't a static reader taking the photo's path first and answering a HashMap");
        Method exif = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).contains(EXIF_IMAGE_DATA) && featureParams(m).contains(FEATURE_STRING)
                && holds(m, GPS_LATITUDE), "the photo Exif reader asking for " + GPS_LATITUDE);
        Map<Integer, Integer> stores = new TreeMap<>();
        List<Instruction> body = instructions(exif);
        for (int k = 0; k < body.size(); k++) {
            if (body.get(k).getOpcode() != Opcode.IPUT_OBJECT) continue;
            FieldReference field = (FieldReference) ((ReferenceInstruction) body.get(k)).getReference();
            if (field.getDefiningClass().equals(EXIF_IMAGE_DATA) && field.getType().equals("Ljava/lang/Double;")) stores.put(k, registerA(body.get(k)));
        }
        requireFeature(stores.size() == 2, featureSig(exif) + " stores " + stores.size() + " coordinates, not 2");
        return new PhotoSites(file, featureParameterRegister(file, fileString), image, featureImagePath(image), camera, exif, stores);
    }

    /**
     * The register of the String parameter the image uploader makes a file of: the one a static
     * String-to-File call is handed, as it is or through an object move made of it before the call.
     */
    static int featureImagePath(Method image) {
        Map<Integer, Integer> strings = new HashMap<>();
        for (int p = 0; p < image.getParameterTypes().size(); p++) {
            if (image.getParameterTypes().get(p).toString().equals(FEATURE_STRING)) strings.put(featureParameterRegister(image, p), p);
        }
        List<Instruction> body = instructions(image);
        Set<Integer> made = new TreeSet<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            if (!isStaticInvoke(i.getOpcode())) continue;
            MethodReference called = callee(i);
            if (!featureParams(called).equals(List.of(FEATURE_STRING)) || !called.getReturnType().equals("Ljava/io/File;")) continue;
            int register = invokeRegisters(i)[0];
            Integer parameter = strings.get(register);
            for (int back = k - 1; parameter == null && back >= 0; back--) {
                Instruction writer = body.get(back);
                if (!featureWrites(writer, register)) continue;
                if (FEATURE_OBJECT_MOVES.contains(writer.getOpcode())) parameter = strings.get(((TwoRegisterInstruction) writer).getRegisterB());
                break;
            }
            if (parameter != null) made.add(parameter);
        }
        return featureParameterRegister(image, featureOne(new ArrayList<>(made), "the String " + featureSig(image) + " makes a file of"));
    }

    /**
     * Strip photo location and camera data asks for the path to upload first thing in both
     * uploaders, on the path's own register; asks first thing in the camera details reader and
     * answers an empty HashMap on a yes; and hands each coordinate the Exif reader stores to the
     * extension right before the store. Nothing else in the host calls any of the three.
     */
    static void featurePhotoMetadata(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        PhotoSites sites = featurePhotoSites(clean);
        String file = featureSig(sites.fileUploader()), image = featureSig(sites.imageUploader());
        String camera = featureSig(sites.cameraData()), exif = featureSig(sites.exifReader());
        System.out.println("[diff] threads-feature stripPhotoMetadata: uploaders " + file + " (v" + sites.filePath() + ") and " + image
                + " (v" + sites.imagePath() + "), camera details " + camera + ", coordinates " + sites.coordinates() + " of " + exif);
        featureBody(sites.fileUploader(), featureMethod(patched, file), 0, Map.of(0, sites.filePath()), UPLOAD_PATH);
        featureBody(sites.imageUploader(), featureMethod(patched, image), 0, Map.of(0, sites.imagePath()), UPLOAD_PATH);
        featureBody(sites.exifReader(), featureMethod(patched, exif), 0, sites.coordinates(), PHOTO_LOCATION);
        FeatureInsert empty = featureAskFirst(camera, SKIPS_CAMERA_DATA, Opcode.IF_EQZ,
                List.of(Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT));
        FeatureInsert emptyMap = (now, at) -> {
            int length = empty.check(now, at);
            requireFeature(reference(now.get(at + 3)).equals("Ljava/util/HashMap;") && registerA(now.get(at + 3)) == 0
                    && reference(now.get(at + 4)).equals("Ljava/util/HashMap;-><init>()V") && callRegisters(now.get(at + 4)).equals(List.of(0))
                    && registerA(now.get(at + 5)) == 0, camera + " doesn't answer a new empty HashMap in v0 on a yes");
            return length;
        };
        featureBody(sites.cameraData(), featureMethod(patched, camera), 0, Map.of(), "", null, Map.of(0, emptyMap));
        featureHostCalls(patched, UPLOAD_PATH, Map.of(file, 1, image, 1));
        featureHostCalls(patched, SKIPS_CAMERA_DATA, Map.of(camera, 1));
        featureHostCalls(patched, PHOTO_LOCATION, Map.of(exif, 2));
    }

    /** Left out, the four methods are as Threads shipped them and nothing in the host calls the extension's three. */
    static void featureOmittedPhotoMetadata(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        for (String call : List.of(UPLOAD_PATH, SKIPS_CAMERA_DATA, PHOTO_LOCATION)) featureHostCalls(patched, call, Map.of());
        PhotoSites sites = featurePhotoSites(clean);
        for (Method stock : List.of(sites.fileUploader(), sites.imageUploader(), sites.cameraData(), sites.exifReader())) featureShipped(patched, stock);
    }
}
