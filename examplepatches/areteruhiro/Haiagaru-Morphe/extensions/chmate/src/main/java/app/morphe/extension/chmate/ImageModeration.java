package app.morphe.extension.chmate;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.Collections;

/** Optional local classifier with a model bundled at patch time or downloaded by the user. */
final class ImageModeration {
    static final String ADULT="imageModerationAdult", GORE="imageModerationGore", LIST="imageModerationList";
    static final String MODEL="haiagaru/image-moderation/model.onnx";
    static final int UNKNOWN=-1, GORE_BIT=1, ADULT_BIT=2;
    private static volatile Boolean installed;
    private static volatile boolean failed;
    private static OrtSession session;
    private static final int SIZE=224;

    static boolean available(Context context){
        if(android.os.Build.VERSION.SDK_INT<24)return false;
        if(installed==null){
            if(downloaded(context).isFile()&&runtimeReady(context))installed=true;
            else try(InputStream input=context.getAssets().open(MODEL)){installed=true;}
            catch(java.io.IOException missing){installed=false;}
        }
        return installed;
    }
    static int selected(){
        return (FeatureSwitches.enabled(GORE,false)?GORE_BIT:0)|(FeatureSwitches.enabled(ADULT,false)?ADULT_BIT:0);
    }
    static boolean canDownload(Context context){
        if(android.os.Build.VERSION.SDK_INT<24)return false;
        return OptionalRuntimeAssets.marker(context,"haiagaru/image-moderation/runtime-installed")
                || (OptionalRuntimeAssets.supported(context)
                && OptionalRuntimeAssets.marker(context,"haiagaru/image-moderation/runtime-downloadable"));
    }
    private static boolean runtimeReady(Context context){
        return OptionalRuntimeAssets.marker(context,"haiagaru/image-moderation/runtime-installed")
                || OptionalRuntimeAssets.present(context,"onnxruntime") && OptionalRuntimeAssets.present(context,"onnxruntime4j_jni");
    }
    static long downloadBytes(Context context){
        return OptionalRuntimeAssets.MODEL_BYTES+(runtimeReady(context)?0:OptionalRuntimeAssets.ORT_BYTES);
    }
    private static java.io.File downloaded(Context context){return new java.io.File(context.getFilesDir(),"haiagaru-image-moderation.onnx");}
    static synchronized void download(Context context) throws Exception {
        if (available(context)) return;
        if(!canDownload(context))throw new java.io.IOException("画像検出用の実行ライブラリがありません");
        if(!runtimeReady(context))OptionalRuntimeAssets.download(context,OptionalRuntimeAssets.ORT);
        java.net.URL url=new java.net.URL("https://github.com/areteruhiro/Haiagaru-Morphe/releases/download/1.88.3/haiagaru-image-moderation-model.zip");
        javax.net.ssl.HttpsURLConnection connection=(javax.net.ssl.HttpsURLConnection)url.openConnection();
        connection.setConnectTimeout(15000);connection.setReadTimeout(30000);
        java.io.File archive=java.io.File.createTempFile("moderation-",".zip",context.getCacheDir());
        try{
            if(connection.getResponseCode()!=200)throw new java.io.IOException("ダウンロードに失敗しました");
            try(InputStream input=connection.getInputStream();java.io.FileOutputStream out=new java.io.FileOutputStream(archive)){
                copyLimited(input,out,16*1024*1024);
            }
            try(java.util.zip.ZipFile zip=new java.util.zip.ZipFile(archive)){
                java.util.zip.ZipEntry entry=zip.getEntry("assets/"+MODEL);
                if(entry==null||entry.isDirectory())throw new java.io.IOException("モデルが見つかりません");
                java.security.MessageDigest digest=java.security.MessageDigest.getInstance("SHA-256");
                android.util.AtomicFile target=new android.util.AtomicFile(downloaded(context));
                java.io.FileOutputStream out=target.startWrite();
                try(InputStream input=new java.security.DigestInputStream(zip.getInputStream(entry),digest)){
                    copyLimited(input,out,24*1024*1024);
                    StringBuilder hash=new StringBuilder();for(byte b:digest.digest())hash.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
                    if(!hash.toString().equals("8c28c49d9075f3ad15ebdc2961f02d5b3f99be944815b848b49c9f0e6f3fb689"))
                        throw new java.io.IOException("モデルの検証に失敗しました");
                    target.finishWrite(out);
                    installed=true;
                    failed=false;
                }catch(Exception error){target.failWrite(out);throw error;}
            }
        }finally{connection.disconnect();archive.delete();}
    }
    private static void copyLimited(InputStream input,java.io.OutputStream out,int limit) throws java.io.IOException {
        byte[] buffer=new byte[8192];int total=0;
        for(int n;(n=input.read(buffer))!=-1;){
            total+=n;if(total>limit)throw new java.io.IOException("ファイルが大きすぎます");
            out.write(buffer,0,n);
        }
    }
    static synchronized int classify(Context context,Bitmap bitmap){
        if(!available(context)||failed)return UNKNOWN;
        try{
            OrtEnvironment environment=OrtEnvironment.getEnvironment();
            if(session==null){
                try(InputStream stream=downloaded(context).isFile()?new java.io.FileInputStream(downloaded(context)):context.getAssets().open(MODEL);
                    ByteArrayOutputStream bytes=new ByteArrayOutputStream(14*1024*1024);
                    OrtSession.SessionOptions options=new OrtSession.SessionOptions()){
                    byte[] chunk=new byte[8192];int n;
                    while((n=stream.read(chunk))!=-1)bytes.write(chunk,0,n);
                    options.setIntraOpNumThreads(1);
                    session=environment.createSession(bytes.toByteArray(),options);
                }
            }
            Bitmap input=Bitmap.createScaledBitmap(bitmap,SIZE,SIZE,true);
            int[] pixels=new int[SIZE*SIZE];
            try{input.getPixels(pixels,0,SIZE,0,0,SIZE,SIZE);}
            finally{if(input!=bitmap)input.recycle();}
            // This ONNX export performs normalization and softmax internally.
            float[] rgb=new float[3*pixels.length];
            for(int channel=0;channel<3;channel++){
                int shift=16-channel*8;
                for(int i=0;i<pixels.length;i++)rgb[channel*pixels.length+i]=(pixels[i]>>shift)&255;
            }
            try(OnnxTensor tensor=OnnxTensor.createTensor(environment,FloatBuffer.wrap(rgb),new long[]{1,3,SIZE,SIZE});
                OrtSession.Result output=session.run(Collections.singletonMap(session.getInputNames().iterator().next(),tensor))){
                float[] probability=((float[][])output.get(0).getValue())[0];
                if(probability.length!=3||Float.isNaN(probability[0])||Float.isNaN(probability[1]))return UNKNOWN;
                return (probability[0]>=.5?GORE_BIT:0)|(probability[1]>=.5?ADULT_BIT:0);
            }
        }catch(Exception|LinkageError error){
            Log.w("Haiagaru","Optional image classifier unavailable",error);
            failed=true;
            return UNKNOWN;
        }
    }
    private ImageModeration(){}
}
