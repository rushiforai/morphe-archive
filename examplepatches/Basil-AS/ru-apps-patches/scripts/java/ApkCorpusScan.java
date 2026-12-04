import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.util.ReferenceUtil;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Read-only DEX evidence. API references and SDK presence do not prove execution. */
public final class ApkCorpusScan {
    static Map<String,Object> obj(Object... pairs) {
        Map<String,Object> out=new LinkedHashMap<>();
        for(int i=0;i<pairs.length;i+=2) out.put((String)pairs[i],pairs[i+1]);
        return out;
    }
    static final Map<String,String> SDK_PREFIXES=new LinkedHashMap<>();
    static {
        SDK_PREFIXES.put("AppMetrica","Lio/appmetrica/");
        SDK_PREFIXES.put("YandexMetricaLegacy","Lcom/yandex/metrica/");
        SDK_PREFIXES.put("AppsFlyer","Lcom/appsflyer/");
        SDK_PREFIXES.put("MyTracker","Lcom/my/tracker/");
        SDK_PREFIXES.put("FirebaseAnalytics","Lcom/google/firebase/analytics/");
        SDK_PREFIXES.put("FirebaseMessaging","Lcom/google/firebase/messaging/");
        SDK_PREFIXES.put("FirebaseCrashlytics","Lcom/google/firebase/crashlytics/");
        SDK_PREFIXES.put("GoogleAds","Lcom/google/android/gms/ads/");
        SDK_PREFIXES.put("YandexAds","Lcom/yandex/mobile/ads/");
        SDK_PREFIXES.put("MyTarget","Lcom/my/target/");
        SDK_PREFIXES.put("Sentry","Lio/sentry/");
        SDK_PREFIXES.put("Adjust","Lcom/adjust/");
        SDK_PREFIXES.put("Amplitude","Lcom/amplitude/");
        SDK_PREFIXES.put("RuStore","Lru/rustore/");
        SDK_PREFIXES.put("Huawei","Lcom/huawei/");
        SDK_PREFIXES.put("Kaspersky","Lcom/kavsdk/");
        SDK_PREFIXES.put("RootBeer","Lcom/scottyab/rootbeer/");
        SDK_PREFIXES.put("FreeRASP","Lcom/aheaditec/talsec/");
    }
    static String category(MethodReference ref) {
        String owner=ref.getDefiningClass(),name=ref.getName();
        if(owner.equals("Landroid/net/NetworkCapabilities;") && (name.equals("hasTransport")||name.equals("hasCapability"))) return "network_capabilities";
        if(owner.equals("Ljava/net/NetworkInterface;") && (name.equals("getName")||name.equals("getByName")||name.equals("getNetworkInterfaces")||name.equals("isUp")||name.equals("getMTU"))) return "network_interfaces";
        if(owner.equals("Landroid/net/NetworkInfo;") && (name.equals("getType")||name.equals("getTypeName"))) return "legacy_network_type";
        if(owner.equals("Landroid/net/Proxy;")||owner.equals("Ljava/net/ProxySelector;")) return "proxy_api";
        if(owner.equals("Landroid/content/pm/PackageManager;") && (name.equals("getPackageInfo")||name.equals("getInstalledPackages")||name.equals("getInstalledApplications")||name.equals("hasSigningCertificate"))) return "package_visibility_or_signature";
        if((owner.equals("Ljava/lang/System;")||owner.equals("Ljava/lang/Runtime;")) && (name.equals("loadLibrary")||name.equals("load"))) return "native_loading";
        if(owner.startsWith("Lcom/google/android/gms/ads/identifier/")||owner.startsWith("Lcom/huawei/hms/ads/identifier/")) return "advertising_id";
        if((owner.startsWith("Lcom/yandex/mobile/ads/")||owner.startsWith("Lcom/google/android/gms/ads/")) && (name.startsWith("loadAd")||name.equals("show")||name.equals("initialize"))) return "ad_sdk_operation";
        if((owner.startsWith("Lio/appmetrica/")||owner.startsWith("Lcom/yandex/metrica/")||owner.startsWith("Lcom/appsflyer/")||owner.startsWith("Lcom/my/tracker/")) && (name.equals("start")||name.equals("activate")||name.equals("init")||name.startsWith("report")||name.startsWith("track")||name.equals("logEvent"))) return "telemetry_sdk_operation";
        if(owner.equals("Lcom/appsflyer/internal/AFf1fSDK;")&&name.equals("AFLogger")&&ref.getReturnType().equals("Z")) return "appsflyer_stopped_state";
        return null;
    }
    static List<Integer> registers(Instruction ins) {
        List<Integer> r=new ArrayList<>();
        if(ins instanceof FiveRegisterInstruction) {
            FiveRegisterInstruction x=(FiveRegisterInstruction)ins;
            int[] all={x.getRegisterC(),x.getRegisterD(),x.getRegisterE(),x.getRegisterF(),x.getRegisterG()};
            for(int i=0;i<x.getRegisterCount();i++)r.add(all[i]);
        } else if(ins instanceof RegisterRangeInstruction) {
            RegisterRangeInstruction x=(RegisterRangeInstruction)ins;
            for(int i=0;i<x.getRegisterCount();i++)r.add(x.getStartRegister()+i);
        } else if(ins instanceof ThreeRegisterInstruction) {
            ThreeRegisterInstruction x=(ThreeRegisterInstruction)ins;
            r.add(x.getRegisterA());r.add(x.getRegisterB());r.add(x.getRegisterC());
        } else if(ins instanceof TwoRegisterInstruction) {
            TwoRegisterInstruction x=(TwoRegisterInstruction)ins;r.add(x.getRegisterA());r.add(x.getRegisterB());
        } else if(ins instanceof OneRegisterInstruction) r.add(((OneRegisterInstruction)ins).getRegisterA());
        return r;
    }
    static String hex(byte[] value) {
        StringBuilder s=new StringBuilder();for(byte b:value)s.append(String.format("%02x",b&255));return s.toString();
    }
    static String sha(Path path)throws Exception {
        MessageDigest d=MessageDigest.getInstance("SHA-256");try(InputStream in=Files.newInputStream(path)){byte[] b=new byte[1<<20];for(int n;(n=in.read(b))!=-1;)d.update(b,0,n);}return hex(d.digest());
    }
    // Same operand-complete format as Method.appInterfaceCanonical in the patcher.
    // It pins method/register identity, branch destinations and handler boundaries;
    // unlike raw DEX hashes it survives pool reordering during a split merge.
    static String canonical(Method method,List<Instruction> code,int[] addresses) {
        StringBuilder text=new StringBuilder(ReferenceUtil.getMethodDescriptor(method)).append('\n');
        var impl=method.getImplementation();
        text.append(method.getAccessFlags()).append(':').append(impl.getRegisterCount()).append(':').append(code.size()).append('\n');
        for(int i=0;i<code.size();i++) {
            Instruction ins=code.get(i);
            if(ins instanceof SwitchPayload || ins instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload || ins instanceof DualReferenceInstruction)
                throw new IllegalArgumentException("Unsupported canonical operand: "+ins.getOpcode());
            List<String> regs=new ArrayList<>();for(int register:registers(ins))regs.add(Integer.toString(register));
            String literal=ins instanceof WideLiteralInstruction ? Long.toString(((WideLiteralInstruction)ins).getWideLiteral()):"";
            String reference=ins instanceof ReferenceInstruction ? ReferenceUtil.getReferenceString(((ReferenceInstruction)ins).getReference()):"";
            String destination="";
            if(ins instanceof OffsetInstruction) {
                int target=Arrays.binarySearch(addresses,addresses[i]+((OffsetInstruction)ins).getCodeOffset());
                if(target<0)throw new IllegalArgumentException("Non-instruction branch target");
                destination=Integer.toString(target);
            }
            text.append(i).append('|').append(ins.getOpcode()).append('|').append(String.join(",",regs)).append('|')
                .append(literal).append('|').append(reference).append('|').append(destination).append('\n');
        }
        for(var block:impl.getTryBlocks()) {
            text.append("try|").append(Arrays.binarySearch(addresses,block.getStartCodeAddress())).append('|')
                .append(Arrays.binarySearch(addresses,block.getStartCodeAddress()+block.getCodeUnitCount())).append('|');
            for(var handler:block.getExceptionHandlers())text.append(handler.getExceptionType()).append(':').append(Arrays.binarySearch(addresses,handler.getHandlerCodeAddress())).append(',');
            text.append('\n');
        }
        return text.toString();
    }
    static Object instruction(Instruction ins,int index,int address) throws Exception {
        Map<String,Object> out=obj("index",index,"address_code_units",address,"opcode",ins.getOpcode().name,"registers",registers(ins));
        if(ins instanceof WideLiteralInstruction)out.put("literal",((WideLiteralInstruction)ins).getWideLiteral());
        if(ins instanceof OffsetInstruction)out.put("target_code_units",address+((OffsetInstruction)ins).getCodeOffset());
        if(ins instanceof ReferenceInstruction) {
            Reference ref=((ReferenceInstruction)ins).getReference();
            if(ref instanceof StringReference) {
                String s=((StringReference)ref).getString();
                if(s.length()<=80 && !s.matches("[a-zA-Z0-9_=-]{24,}") && !s.contains("?"))out.put("string",s);
                else out.put("string_sha256",hex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8))));
            } else out.put("reference",ReferenceUtil.getReferenceString(ref));
        }
        return out;
    }
    static boolean fullMethod(Method m) {
        String c=m.getDefiningClass(),n=m.getName();
        return (c.startsWith("Lru/ozon/app/android/ads/widgets/")&&n.equals("canMap")) ||
            (c.equals("Lcom/appsflyer/internal/AFi1wSDK;")&&n.equals("valueOf")&&m.getReturnType().equals("Z")) ||
            (c.equals("Lcom/appsflyer/internal/AFi1sSDK;")&&n.equals("getCurrencyIso4217Code")&&m.getReturnType().equals("Z")) ||
            (c.equals("Lru/dublgis/dgismobile/DeviceState;")&&n.equals("hasVpnNetworkInterface")) ||
            (c.equals("Lru/dublgis/dgismobile/DeviceState;")&&n.equals("isVpnInterfaceName")) ||
            (c.equals("Lcom/appsflyer/internal/AFh1dSDK;")&&n.equals("AFInAppEventType")&&m.getReturnType().equals("Z")) ||
            (c.equals("Lnwl/a;")&&n.equals("x")&&m.getReturnType().equals("Z")) ||
            (c.equals("Lcom/appsflyer/internal/AFa1tSDK;")&&Set.of("start", "unregisterClient", "init", "stop", "isStopped", "AFKeystoreWrapper").contains(n)) ||
            c.equals("Lcom/appsflyer/internal/AFf1fSDK;") ||
            (c.equals("Lcom/appsflyer/internal/AFe1kSDK;")&&n.equals("registerClient")) ||
            (c.equals("Lcom/appsflyer/internal/AFg1mSDK;")&&n.equals("registerClient")) ||
            (c.equals("Lcom/appsflyer/internal/AFg1tSDK;")&&n.equals("d")&&m.getParameterTypes().size()==2&&m.getParameterTypes().get(0).toString().equals("Lcom/appsflyer/internal/AFh1pSDK;")) ||
            c.equals("Lru/cbdc/u6;") || c.equals("Lpg3/d;") ||
            c.equals("Lru/ozon/fintech/analytic/base/providers/providers/NetworkInfoProvider;") ||
            c.equals("Lru/ozon/app/android/analytics/tracker/OzonTrackerSettings;") ||
            c.equals("Lru/ozon/app/android/checkoutcomposer/stickyNotification/presentation/mapper/StickyNotificationMapper;") ||
            c.equals("Lru/ozon/app/android/checkoutcomposer/paymentInfoV2/presentation/dynamicElements/AtomVH;") ||
            c.equals("Lru/ozon/app/android/checkoutcomposer/stickyBadgeInfoV2/presentation/StickyBadgeInfoV2WidgetKt;");
    }
    public static void main(String[] args)throws Exception {
        Path apk=Paths.get(args[0]), output=Paths.get(args[1]);
        var container=DexFileFactory.loadDexContainer(apk.toFile(),Opcodes.getDefault());
        Map<String,Integer> sdk=new LinkedHashMap<>(), refs=new TreeMap<>(), categoryCounts=new TreeMap<>();
        List<Object> callSites=new ArrayList<>(), selected=new ArrayList<>();
        int classes=0,methods=0,nativeMethods=0,duplicateClasses=0;
        Set<String> seen=new HashSet<>();
        for(String entry:container.getDexEntryNames()) {
            for(ClassDef c:container.getEntry(entry).getDexFile().getClasses()) {
                classes++;if(!seen.add(c.getType()))duplicateClasses++;
                for(var sdkEntry:SDK_PREFIXES.entrySet())if(c.getType().startsWith(sdkEntry.getValue()))sdk.merge(sdkEntry.getKey(),1,Integer::sum);
                for(Method m:c.getMethods()) {
                    methods++;if((m.getAccessFlags()&0x100)!=0)nativeMethods++;
                    if(m.getImplementation()==null)continue;
                    List<Instruction> code=new ArrayList<>();m.getImplementation().getInstructions().forEach(code::add);
                    int[] addresses=new int[code.size()+1];for(int i=0;i<code.size();i++)addresses[i+1]=addresses[i]+code.get(i).getCodeUnits();
                    String descriptor=ReferenceUtil.getMethodDescriptor(m);
                    if(fullMethod(m)) {
                        List<Object> all=new ArrayList<>();for(int i=0;i<code.size();i++)all.add(instruction(code.get(i),i,addresses[i]));
                        Map<String,Object> evidence=obj("dex",entry,"class",c.getType(),"superclass",c.getSuperclass(),"method",descriptor,"access_flags",m.getAccessFlags(),"registers",m.getImplementation().getRegisterCount(),"try_count",m.getImplementation().getTryBlocks().size(),"instructions",all);
                        try {
                            evidence.put("canonical_sha256",hex(MessageDigest.getInstance("SHA-256").digest(canonical(m,code,addresses).getBytes(java.nio.charset.StandardCharsets.UTF_8))));
                        } catch(IllegalArgumentException ex) { evidence.put("canonical_unavailable",ex.getMessage()); }
                        selected.add(evidence);
                    }
                    for(int i=0;i<code.size();i++) {
                        Instruction ins=code.get(i);
                        if(!(ins instanceof ReferenceInstruction)||!(((ReferenceInstruction)ins).getReference() instanceof MethodReference)||!ins.getOpcode().name.startsWith("invoke-"))continue;
                        MethodReference ref=(MethodReference)((ReferenceInstruction)ins).getReference();String category=category(ref);if(category==null)continue;
                        String name=ReferenceUtil.getMethodDescriptor(ref);refs.merge(name,1,Integer::sum);categoryCounts.merge(category,1,Integer::sum);
                        if(category.equals("telemetry_sdk_operation")||category.equals("ad_sdk_operation")) {
                            callSites.add(obj("dex",entry,"method",descriptor,"instruction_index",i,"category",category,"reference",name,"registers",registers(ins)));
                        } else {
                            List<Object> window=new ArrayList<>();for(int j=Math.max(0,i-5);j<Math.min(code.size(),i+5);j++)window.add(instruction(code.get(j),j,addresses[j]));
                            callSites.add(obj("dex",entry,"method",descriptor,"instruction_index",i,"category",category,"reference",name,"register_count",m.getImplementation().getRegisterCount(),"instruction_count",code.size(),"window",window));
                        }
                    }
                }
            }
        }
        Map<String,Object> result=obj("schema_version",1,"apk_file",apk.getFileName().toString(),"apk_sha256",sha(apk),"dex_entries",container.getDexEntryNames(),"class_count",classes,"method_count",methods,"native_method_count",nativeMethods,"duplicate_classes",duplicateClasses,"sdk_class_counts",sdk,"category_call_counts",categoryCounts,"api_call_counts",refs,"call_sites",callSites,"selected_methods",selected,"runtime_observed",false,"interpretation","Class presence and call sites do not prove runtime execution, telemetry transmission, VPN detection, maliciousness or a safe patch boundary.");
        Files.createDirectories(output.toAbsolutePath().getParent());Files.writeString(output,new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(result)+"\n");
        System.out.println(new GsonBuilder().create().toJson(obj("file",apk.getFileName().toString(),"classes",classes,"methods",methods,"native_methods",nativeMethods,"sdk",sdk,"categories",categoryCounts,"selected_methods",selected.size())));
    }
}
