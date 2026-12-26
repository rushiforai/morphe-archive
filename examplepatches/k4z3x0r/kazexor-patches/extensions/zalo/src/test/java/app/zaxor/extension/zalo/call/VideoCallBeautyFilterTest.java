package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

public class VideoCallBeautyFilterTest {

    private static final String STOCK_OES_RECT =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform samplerExternalOES oes_tex;\n"
        + "void main() {\n"
        + "  gl_FragColor = texture2D(oes_tex, interp_tc);\n"
        + "}\n";

    private static final String STOCK_BLUR_OES_CORNER =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "varying vec2 real_coord;\n"
        + "uniform samplerExternalOES oes_tex;\n"
        + "uniform float exposureValue;\n"
        + "uniform float viewWidth;\n"
        + "uniform float viewHeight;\n"
        + "uniform float cornerRadius;\n"
        + "bool isOutsideCorners() { return false; }\n"
        + "void main() { gl_FragColor = texture2D(oes_tex, interp_tc); }\n";

    private static final String STOCK_BLUR_OES_CIRCLE =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "varying vec2 real_coord;\n"
        + "uniform samplerExternalOES oes_tex;\n"
        + "uniform float exposureValue;\n"
        + "void main() { float r2 = 0.1; if (r2 > 0.25) gl_FragColor = vec4(0.0); else gl_FragColor = texture2D(oes_tex, interp_tc); }\n";

    private static final String STOCK_BLACK_CORNER =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform samplerExternalOES oes_tex;\n"
        + "void main() { gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0); }\n";

    private static final String STOCK_REMOTE_YUV =
        "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform sampler2D y_tex;\n"
        + "uniform sampler2D u_tex;\n"
        + "uniform sampler2D v_tex;\n"
        + "void main() { gl_FragColor = vec4(1.0); }\n";

    private static final String STOCK_ZRGB =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform samplerExternalOES oesTex;\n"
        + "void main() { gl_FragColor = texture2D(oesTex, interp_tc); }\n";

    private static final String STOCK_YUV_CONVERTER_OES =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform samplerExternalOES tex;\n"
        + "uniform vec2 xUnit;\n"
        + "uniform vec4 coeffs;\n"
        + "void main() { gl_FragColor = vec4(1.0); }\n";

    @After
    public void tearDown() {
        VideoCallBeautyFilter.resetRuntimeStateForTest();
    }

    @Test
    public void rewritesAllLocalCameraOesShadersWhilePreservingUniformsAndMasks() {
        String rect = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_OES_RECT);
        assertNotEquals(STOCK_OES_RECT, rect);
        assertTrue(rect.startsWith("#extension GL_OES_EGL_image_external : require\n"));
        assertTrue(rect.contains("uniform samplerExternalOES oes_tex;"));
        assertTrue(rect.contains("uniform vec4 uKxBeautyA;"));
        assertTrue(rect.contains("uniform vec4 uKxBeautyB;"));
        assertTrue(rect.contains("kxApplyStudioBeauty(interp_tc, src.rgb, 0.0)"));
        assertTrue(rect.contains("kxHardLight("));
        assertFalse("GLSL ES 1.00 forbids passing samplerExternalOES as a function parameter (#104/#105)",
            rect.contains("kxApplyStudioBeauty(samplerExternalOES"));
        assertFalse("Regular OES shader must not add unused exposureValue", rect.contains("exposureValue"));
        // Idempotent when called twice
        assertEquals(rect, VideoCallBeautyFilter.rewriteFragmentShader(rect));

        // Plain OES shader that still declares varying real_coord must keep real_coord (#104)
        String rectWithRealCoord = STOCK_OES_RECT.replace(
            "varying vec2 interp_tc;\n", "varying vec2 interp_tc;\nvarying vec2 real_coord;\n");
        String rectWithRealCoordOut = VideoCallBeautyFilter.rewriteFragmentShader(rectWithRealCoord);
        assertTrue(rectWithRealCoordOut.contains("varying vec2 real_coord;"));

        String corner = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_BLUR_OES_CORNER);
        assertTrue(corner.contains("uniform float exposureValue;"));
        assertTrue(corner.contains("uniform float viewWidth;"));
        assertTrue(corner.contains("uniform float viewHeight;"));
        assertTrue(corner.contains("uniform float cornerRadius;"));
        assertTrue(corner.contains("isOutsideCorners()"));
        assertTrue(corner.contains("kxApplyStudioBeauty(interp_tc, src.rgb, 1.0)"));
        assertFalse(corner.contains("kxApplyStudioBeauty(samplerExternalOES"));

        String circle = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_BLUR_OES_CIRCLE);
        assertTrue(circle.contains("varying vec2 real_coord;"));
        assertTrue(circle.contains("uniform float exposureValue;"));
        assertTrue(circle.contains("dot(d, d) > 0.25"));

        String zrgb = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_ZRGB);
        assertTrue(zrgb.contains("uniform samplerExternalOES oesTex;"));
        assertTrue(zrgb.contains("kxApplyStudioBeauty(interp_tc, src.rgb, 0.0)"));
        assertTrue(zrgb.contains("texture2D(oesTex,"));
        assertFalse(zrgb.contains("kxApplyStudioBeauty(samplerExternalOES"));

        String yuvConv = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_YUV_CONVERTER_OES);
        assertTrue(yuvConv.contains("uniform samplerExternalOES tex;"));
        assertTrue(yuvConv.contains("uniform vec2 xUnit;"));
        assertTrue(yuvConv.contains("uniform vec4 coeffs;"));
        assertTrue(yuvConv.contains("kxSampleBeauty("));
        assertTrue(yuvConv.contains("kxYuvHardLight("));
    }

    @Test
    public void transformOutgoingMatrixFlipsHorizontallyOnlyWhenEnabledOnFrontCamera() {
        float[] identity = {
            1f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f,
        };
        float[] expectedFlipIdentity = {
            -1f, 0f, 0f, 0f,
             0f, 1f, 0f, 0f,
             0f, 0f, 1f, 0f,
             1f, 0f, 0f, 1f,
        };

        // Disabled -> zero-copy passthrough
        VideoCallBeautyFilter.setConfigForTest(new VideoCallBeautyFilter.Config(false, true, 56, 24, 18, 54, 38, false));
        VideoCallBeautyFilter.setFrontCameraActiveForTest(true);
        assertSame(identity, VideoCallBeautyFilter.transformOutgoingMatrix(identity));

        // Enabled + front camera -> right-multiplies horizontalFlipMatrix (even with beauty OFF)
        VideoCallBeautyFilter.setConfigForTest(new VideoCallBeautyFilter.Config(false, true, 56, 24, 18, 54, 38, true));
        float[] flipped = VideoCallBeautyFilter.transformOutgoingMatrix(identity);
        assertArrayEquals(expectedFlipIdentity, flipped, 1e-6f);
        // Involution: flipping twice recovers original matrix exactly
        assertArrayEquals(identity, VideoCallBeautyFilter.multiplyHorizontalFlip(flipped), 1e-6f);

        // Portrait 90-degree rotated camera matrix: maps (x, y) -> (y, 1 - x)
        float[] rot90 = {
            0f, -1f, 0f, 0f,
            1f,  0f, 0f, 0f,
            0f,  0f, 1f, 0f,
            0f,  1f, 0f, 1f,
        };
        float[] rot90Flipped = VideoCallBeautyFilter.transformOutgoingMatrix(rot90);
        // Evaluate at output left-edge (x=0, y=0.25) -> should sample what original sampled at (x=1, y=0.25) = (0.25, 0)
        float u0 = rot90Flipped[0] * 0f + rot90Flipped[4] * 0.25f + rot90Flipped[12];
        float v0 = rot90Flipped[1] * 0f + rot90Flipped[5] * 0.25f + rot90Flipped[13];
        assertEquals(0.25f, u0, 1e-6f);
        assertEquals(0.0f, v0, 1e-6f);

        // Rear camera -> MUST NOT mirror outgoing video
        VideoCallBeautyFilter.setFrontCameraActiveForTest(false);
        assertSame(rot90, VideoCallBeautyFilter.transformOutgoingMatrix(rot90));

        // Null / malformed matrix guard
        assertEquals(null, VideoCallBeautyFilter.transformOutgoingMatrix(null));
        float[] shortMat = new float[4];
        assertSame(shortMat, VideoCallBeautyFilter.transformOutgoingMatrix(shortMat));
    }

    @Test
    public void mirrorRequiresLiveFrontSessionAndIgnoresStaleStop() {
        float[] matrix = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
        VideoCallBeautyFilter.setConfigForTest(new VideoCallBeautyFilter.Config(false, true, 56, 24, 18, 54, 38, true));
        assertSame(matrix, VideoCallBeautyFilter.transformOutgoingMatrix(matrix));
        Object old = new Object();
        Object current = new Object();
        VideoCallBeautyFilter.recordCameraFacing(old, true);
        VideoCallBeautyFilter.recordCameraFacing(current, true);
        VideoCallBeautyFilter.onCameraStopped(old);
        assertEquals(-1f, VideoCallBeautyFilter.transformOutgoingMatrix(matrix)[0], 0f);
        VideoCallBeautyFilter.onCameraStopped(current);
        assertSame(matrix, VideoCallBeautyFilter.transformOutgoingMatrix(matrix));
    }

    @Test
    public void isolatesSameProgramIdAcrossSeparateEglContextsAndFallsBackWhenGpuCompileFails() {
        VideoCallBeautyFilter.resetRuntimeStateForTest();
        VideoCallBeautyFilter.setShaderCompilerForTest(src -> true);
        VideoCallBeautyFilter.setConfigForTest(VideoCallBeautyFilter.Config.forPreset(true, true, 0));

        AtomicInteger locLookups = new AtomicInteger();
        AtomicInteger uniformWrites = new AtomicInteger();
        VideoCallBeautyFilter.setUniformUploaderForTest(new VideoCallBeautyFilter.UniformUploader() {
            @Override public int getUniformLocation(int program, String name) {
                locLookups.incrementAndGet();
                return "uKxBeautyA".equals(name) ? 3 : 4;
            }
            @Override public void uniform4f(int loc, float x, float y, float z, float w) {
                uniformWrites.incrementAndGet();
            }
            @Override public int getError() {
                return 0;
            }
        });

        Object localCameraShader = new Object();
        Object remoteYuvShader = new Object();

        String localRewritten = VideoCallBeautyFilter.rewriteFragmentShader(localCameraShader, STOCK_OES_RECT);
        assertNotEquals(STOCK_OES_RECT, localRewritten);
        String remotePassthrough = VideoCallBeautyFilter.rewriteFragmentShader(remoteYuvShader, STOCK_REMOTE_YUV);
        assertEquals(STOCK_REMOTE_YUV, remotePassthrough);

        // Both EGLContexts assign OpenGL program ID == 1 (#104 root cause).
        VideoCallBeautyFilter.beginUseProgram(localCameraShader);
        VideoCallBeautyFilter.onUseProgram(1);
        assertEquals("Local camera shader queries 2 uniforms once", 2, locLookups.get());
        assertEquals("Local camera shader uploads 2 vec4 uniforms", 2, uniformWrites.get());

        // Remote YUV shader also has program ID == 1 in its own EGLContext -> MUST make ZERO GL calls.
        VideoCallBeautyFilter.beginUseProgram(remoteYuvShader);
        VideoCallBeautyFilter.onUseProgram(1);
        assertEquals("Remote YUV shader must never trigger glGetUniformLocation", 2, locLookups.get());
        assertEquals("Remote YUV shader must never trigger glUniform4f", 2, uniformWrites.get());

        // Second frame on local camera shader hits cache without repeating glGetUniformLocation.
        VideoCallBeautyFilter.beginUseProgram(localCameraShader);
        VideoCallBeautyFilter.onUseProgram(1);
        assertEquals(2, locLookups.get());
        assertEquals(4, uniformWrites.get());

        // Release evicts shader immediately.
        VideoCallBeautyFilter.onReleaseShader(localCameraShader);
        VideoCallBeautyFilter.beginUseProgram(localCameraShader);
        VideoCallBeautyFilter.onUseProgram(1);
        assertEquals(4, uniformWrites.get());

        // Strict GPU driver compile failure must cleanly fall back to stock source & zero GL calls (#105).
        VideoCallBeautyFilter.setShaderCompilerForTest(src -> false);
        Object strictGpuShader = new Object();
        assertEquals(STOCK_OES_RECT, VideoCallBeautyFilter.rewriteFragmentShader(strictGpuShader, STOCK_OES_RECT));
        VideoCallBeautyFilter.beginUseProgram(strictGpuShader);
        VideoCallBeautyFilter.onUseProgram(1);
        assertEquals(4, uniformWrites.get());
    }

    @Test
    public void leavesRemoteYuvAndBlackShadersCompletelyUntouched() {
        assertEquals(STOCK_REMOTE_YUV, VideoCallBeautyFilter.rewriteFragmentShader(STOCK_REMOTE_YUV));
        assertEquals(STOCK_BLACK_CORNER, VideoCallBeautyFilter.rewriteFragmentShader(STOCK_BLACK_CORNER));
        assertEquals("", VideoCallBeautyFilter.rewriteFragmentShader(""));
        assertEquals(null, VideoCallBeautyFilter.rewriteFragmentShader(null));
    }

    @Test
    public void presetsWarmthNormalizationAndBackupAllowlistAreConsistent() {
        VideoCallBeautyFilter.Config def = VideoCallBeautyFilter.Config.defaults();
        assertFalse("Auto studio beauty defaults cleanly to opt-in OFF", def.enabled);
        assertTrue("Upgrading Zalo's native ugly beauty shader defaults ON", def.upgradeNative);
        assertEquals(VideoCallBeautyFilter.PRESET_NATURAL_SILK, def.matchingPreset());

        for (int i = 0; i < VideoCallBeautyFilter.PRESETS.length; i++) {
            VideoCallBeautyFilter.Config p = VideoCallBeautyFilter.Config.forPreset(true, true, i);
            assertEquals(i, p.matchingPreset());
            assertTrue(p.smoothNorm() >= 0f && p.smoothNorm() <= 1f);
            assertTrue(p.brightNorm() >= 0f && p.brightNorm() <= 1f);
            assertTrue(p.rosyNorm() >= 0f && p.rosyNorm() <= 1f);
            assertTrue(p.warmthSigned() >= -1f && p.warmthSigned() <= 1f);
            assertTrue(p.clarityNorm() >= 0f && p.clarityNorm() <= 1f);
            assertFalse(VideoCallBeautyFilter.presetName(i, true).isEmpty());
            assertFalse(VideoCallBeautyFilter.presetName(i, false).isEmpty());
        }

        VideoCallBeautyFilter.Config neutral = new VideoCallBeautyFilter.Config(true, true, 50, 20, 15, 50, 30);
        assertEquals(0f, neutral.warmthSigned(), 1e-6f);
        assertEquals(-1, neutral.matchingPreset());

        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_ENABLED));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_UPGRADE_NATIVE));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_SMOOTH));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_BRIGHT));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_ROSY));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_WARMTH));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_CLARITY));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_MIRROR_OUTGOING));
    }
}
