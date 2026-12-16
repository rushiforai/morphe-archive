import dev.vtsal.blinkit.extension.OsmGeometry;
public class OsmGeometryTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(OsmGeometry.valid(22.7,72.8));
        check(!OsmGeometry.valid(Double.NaN,72.8));
        check(!OsmGeometry.valid(90,0));
        check(!OsmGeometry.valid(0,181));
        check(Math.abs(OsmGeometry.wrapLongitude(181)+179)<1e-9);
        check(Math.abs(OsmGeometry.mapLibreZoom(64,2,360.0*64/(512*1024))-9)<1e-9);
        check(Double.isNaN(OsmGeometry.mapLibreZoom(0,2,1)));
        double[][] p=OsmGeometry.decodePolyline("_p~iF~ps|U_ulLnnqC_mqNvxq`@");
        check(p!=null&&p.length==3);
        check(Math.abs(p[0][0]-38.5)<1e-9&&Math.abs(p[0][1]+120.2)<1e-9);
        check(Math.abs(p[2][0]-43.252)<1e-9&&Math.abs(p[2][1]+126.453)<1e-9);
        check(OsmGeometry.decodePolyline("_")==null);
        check(OsmGeometry.decodePolyline("!") == null);
        check(OsmGeometry.decodePolyline("") == null);
        double[] explicit=OsmGeometry.explicitCoordinate(java.util.Map.of("latitude","20.1","longitude",73.2));
        check(explicit!=null&&explicit[0]==20.1&&explicit[1]==73.2);
        check(OsmGeometry.explicitCoordinate(java.util.Map.of("latitude",20.1))==null);
        check(OsmGeometry.explicitCoordinate(java.util.Map.of("longitude",73.2))==null);
        check(OsmGeometry.explicitCoordinate(java.util.Map.of("latitude","NaN","longitude",73.2))==null);
        check(OsmGeometry.explicitCoordinate(java.util.Map.of("latitude",0,"longitude",0))==null);
        check(OsmGeometry.explicitCoordinate(java.util.Map.of("latitude",100,"longitude",73))==null);
        check(OsmGeometry.explicitCoordinate(java.util.Map.of("latitude",true,"longitude",73))==null);
        check(OsmGeometry.explicitCoordinate(null)==null);
        // The two device traces: marker received, camera locked, anchor absent.
        check(OsmGeometry.previewSurface(true,false,true,true,false));
        check(OsmGeometry.previewSurface(false,false,true,true,false));
        // A missing marker cannot enable a fallback merely because Maps failed.
        check(!OsmGeometry.previewSurface(false,false,false,true,false));
        // Normal editing or a newly available anchor restores interactive mode.
        check(!OsmGeometry.previewSurface(false,false,true,false,false));
        check(!OsmGeometry.previewSurface(false,false,true,true,true));
        check(!OsmGeometry.previewSurface(false,false,true,false,true));
        // A real review stays read-only even if Google becomes ready.
        check(OsmGeometry.previewSurface(true,false,true,false,true));
        // Explicit edit screen must not be swallowed by the review fallback.
        check(!OsmGeometry.previewSurface(false,true,true,true,false));
        check(!OsmGeometry.previewSurface(false,true,true,false,true));
        check(OsmGeometry.previewSurface(true,true,true,true,false));
        check(OsmGeometry.reviewZoom(24)==16.5);
        check(OsmGeometry.reviewZoom(18)==16.5);
        check(OsmGeometry.reviewZoom(16)==15);
        check(OsmGeometry.reviewZoom(10)==14.5);
        check(OsmGeometry.reviewZoom(Double.NaN)==16);
        check(OsmGeometry.reviewCanSelect(true,true,false,true,true));
        check(!OsmGeometry.reviewCanSelect(true,true,true,true,true));
        check(!OsmGeometry.reviewCanSelect(true,false,false,true,true));
        check(!OsmGeometry.reviewCanSelect(true,true,false,true,false));
        check(!OsmGeometry.reviewCanSelect(true,true,false,false,true));
        check(!OsmGeometry.reviewCanSelect(false,true,false,true,true));
        check(OsmGeometry.sameCoordinate(23,73,23,73));
        check(!OsmGeometry.sameCoordinate(23,73,23.0001,73));
        check(!OsmGeometry.sameCoordinate(23,73,Double.NaN,73));
        OsmGeometry.TapZoomGate taps=new OsmGeometry.TapZoomGate();
        check(!taps.accept(1,1,true));
        taps.release(1);
        check(!taps.accept(1,0,true));
        check(taps.accept(1,1,true));
        check(!taps.accept(1,1,true));
        taps.release(1);taps.cancel();check(!taps.accept(1,2,true));
        taps.release(1);check(!taps.accept(1,3,false));
        taps.release(2);check(!taps.accept(1,4,true));check(taps.accept(2,1,true));
        taps.reset();check(!taps.accept(2,1,true));
        check(OsmGeometry.pollDelay(true,true,true,false,8000)==180);
        check(OsmGeometry.pollDelay(false,true,false,true,8000)==350);
        check(OsmGeometry.pollDelay(false,true,false,false,8000)==900);
        OsmGeometry.SelectionGate gate=new OsmGeometry.SelectionGate();
        // Initial map load, arbitrary server refreshes and repeated idle polls.
        for(int i=0;i<20;i++)check(!gate.consume());
        check(gate.begin());
        for(int i=0;i<20;i++)check(!gate.begin());
        check(gate.pending()&&gate.consume());
        for(int i=0;i<20;i++)check(!gate.consume());
        check(gate.begin());gate.cancel();check(!gate.consume());
        check(gate.begin());check(gate.consume());check(!gate.pending());
        check(OsmGeometry.followCenter(0,10,10,12)==6);
        check(OsmGeometry.followCenter(0,10,0,12)==4);
        check(OsmGeometry.followCenter(0,10,10,10)==5);
        check(OsmGeometry.followCenter(0,10,5,12)==5);
        check(OsmGeometry.recoveryDelay(1)==25000L);
        check(OsmGeometry.recoveryDelay(2)==50000L);
        check(OsmGeometry.recoveryDelay(99)==200000L);
        System.out.println("OSM geometry, permission, coordinate and single-update gesture checks passed");
    }
}
