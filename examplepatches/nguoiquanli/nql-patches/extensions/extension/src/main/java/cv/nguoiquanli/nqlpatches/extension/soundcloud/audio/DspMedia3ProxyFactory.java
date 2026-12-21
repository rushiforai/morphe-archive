package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;

/**
 * Creates dynamic Media3 AudioProcessor proxies without any androidx.* compile-time imports
 * and without hardcoding R8-obfuscated method names.
 */
final class DspMedia3ProxyFactory {

    private static volatile Class<?> cachedInterface;
    private static volatile Method mConfigure;
    private static volatile Method mQueueInput;
    private static volatile Method mGetOutput;
    private static volatile Method mQueueEndOfStream;
    private static volatile Method mIsActive;
    private static volatile Method mIsEnded;
    private static volatile Method mFlush;
    private static volatile Method mFlushMetadata;
    private static volatile Method mGetDuration;
    private static volatile Method mReset;

    private DspMedia3ProxyFactory() {
    }

    static Object create(Class<?> audioProcessorInterface, final AudioDspProcessor dsp) {
        if (audioProcessorInterface == null) return null;
        ensureMethods(audioProcessorInterface);

        final int[] fmtScratch = new int[3];
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if (method.equals(mQueueInput)) {
                dsp.queueInput((ByteBuffer) args[0]);
                return null;
            }
            if (method.equals(mGetOutput)) {
                ByteBuffer out = dsp.getOutput();
                return out != null ? out : PlaybackBridge.getEmptyByteBuffer();
            }
            if (method.equals(mConfigure)) {
                PlaybackBridge.readAudioFormat(args[0], fmtScratch);
                dsp.configure(fmtScratch[0], fmtScratch[1], fmtScratch[2]);
                if (!dsp.isConfiguredActive()) {
                    return PlaybackBridge.getNotSetAudioFormat();
                }
                return PlaybackBridge.newAudioFormat(
                        dsp.getOutSampleRate(),
                        dsp.getOutChannels(),
                        dsp.getOutEncoding()
                );
            }
            if (method.equals(mIsActive)) {
                return dsp.isActive();
            }
            if (method.equals(mIsEnded)) {
                return dsp.isEnded();
            }
            if (method.equals(mQueueEndOfStream)) {
                dsp.queueEndOfStream();
                return null;
            }
            if (method.equals(mFlush) || method.equals(mFlushMetadata)) {
                dsp.flush();
                return null;
            }
            if (method.equals(mReset)) {
                dsp.reset();
                return null;
            }
            if (method.equals(mGetDuration)) {
                return args[0];
            }
            if ("equals".equals(name) && args != null && args.length == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name)) {
                return "MorpheDspAudioProcessor@" + Integer.toHexString(System.identityHashCode(proxy));
            }
            return null;
        };

        return Proxy.newProxyInstance(
                audioProcessorInterface.getClassLoader(),
                new Class<?>[]{audioProcessorInterface},
                handler
        );
    }

    private static void ensureMethods(Class<?> iface) {
        if (cachedInterface == iface && mConfigure != null) return;
        synchronized (DspMedia3ProxyFactory.class) {
            if (cachedInterface == iface && mConfigure != null) return;
            for (Method m : iface.getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                Class<?> r = m.getReturnType();
                String name = m.getName();

                if (p.length == 1 && r == p[0] && p[0] != long.class && p[0] != ByteBuffer.class) {
                    mConfigure = m;
                } else if (p.length == 1 && p[0] == ByteBuffer.class && r == void.class) {
                    mQueueInput = m;
                } else if (p.length == 0 && r == ByteBuffer.class) {
                    mGetOutput = m;
                } else if (p.length == 0 && r == boolean.class) {
                    if ("isActive".equals(name)) {
                        mIsActive = m;
                    } else {
                        mIsEnded = m;
                    }
                } else if (p.length == 0 && r == void.class) {
                    if ("reset".equals(name)) {
                        mReset = m;
                    } else if ("flush".equals(name)) {
                        mFlush = m;
                    } else if (Modifier.isAbstract(m.getModifiers())) {
                        mQueueEndOfStream = m;
                    }
                } else if (p.length == 1 && p[0] == long.class && r == long.class) {
                    mGetDuration = m;
                } else if (p.length == 1 && r == void.class && p[0] != ByteBuffer.class) {
                    mFlushMetadata = m;
                }
            }
            cachedInterface = iface;
        }
    }
}
