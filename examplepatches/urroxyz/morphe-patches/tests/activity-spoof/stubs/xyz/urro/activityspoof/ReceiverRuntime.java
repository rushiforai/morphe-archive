package xyz.urro.activityspoof;
import java.util.*;
/** Records what the hooks hand over; the real registry needs a device. */
final class ReceiverRuntime {
 static final List<Codec.Call> changes=new ArrayList<>();
 static final List<int[]> genuine=new ArrayList<>();
 static boolean active,broken;static byte[] lastSample;
 static void reset(){changes.clear();genuine.clear();active=broken=false;lastSample=null;}
 static void changed(Codec.Call call){if(broken)throw new IllegalStateException("broken");changes.add(call);}
 static void realTransitions(int[] events){genuine.add(events);}
 static boolean active(){return active;}
 static byte[] sampleOverride(byte[] sample){if(broken)throw new IllegalStateException("broken");lastSample=sample;return active?Codec.sample(0,100):null;}
}
