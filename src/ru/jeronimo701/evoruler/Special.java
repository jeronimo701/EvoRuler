package ru.jeronimo701.evoruler;
import java.util.*;
final class Special {
 static final class Mark{final double mm;final String label,detail;final boolean circle;Mark(double m,String l,String d,boolean c){mm=m;label=l;detail=d;circle=c;}}
 static Mark metric(double v){return new Mark(v,trim(v)+" мм","Размер между противоположными гранями",false);}
 static String trim(double v){return java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString().replace('.',',');}
 static Mark inch(int n,int d){return new Mark(25.4*n/d,Measure.fraction(25.4*n/d,d),trim(25.4*n/d)+" мм между гранями",false);}
 static final String[] NAMES={"Обычная шкала","Ключи метрические","Ключи SAE","Внутренние шестигранники","Трубная резьба G"};
 static final int[] SCALE_IDS={0,1,2,4};
 static final String[] SCALE_NAMES={NAMES[0],NAMES[1],NAMES[2],NAMES[4]};
 static int normalizeScale(int id){return id==0||id==1||id==2||id==4?id:0;}
 static String scaleName(int id){for(int i=0;i<SCALE_IDS.length;i++)if(SCALE_IDS[i]==id)return SCALE_NAMES[i];return NAMES[0];}
 static final Mark[][] DATA=new Mark[6][];
 static {DATA[0]=new Mark[0];double[] metric={4,4.5,5,5.5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,32,34,36,38,41,46,50};
 DATA[1]=new Mark[metric.length];for(int i=0;i<metric.length;i++)DATA[1][i]=metric(metric[i]);
 int[] sae={8,9,10,11,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,52,56,60,64};
 DATA[2]=new Mark[sae.length];for(int i=0;i<sae.length;i++)DATA[2][i]=inch(sae[i],32);
 ArrayList<Mark> hex=new ArrayList<>();for(double v:new double[]{0.7,0.9,1.3,1.5,2,2.5,3,4,5,6,7,8,9,10,12,14,17,19})hex.add(metric(v));
 for(int n:new int[]{4,5,6,7,8,9,10,12,14,16,20,24,32,40,48})hex.add(inch(n,64));
 hex.add(new Mark(1.27,"0,050″","1,27 мм между гранями",false));Collections.sort(hex,Comparator.comparingDouble(m->m.mm));DATA[3]=hex.toArray(new Mark[0]);
 String[] pipe={"1/16","1/8","1/4","3/8","1/2","5/8","3/4","7/8","1","1 1/8","1 1/4","1 3/8","1 1/2","1 3/4","2","2 1/4","2 1/2","3","3 1/2","4","5","6"};
 double[] dia={7.723,9.728,13.157,16.662,20.955,22.911,26.441,30.201,33.249,37.897,41.910,44.323,47.803,53.746,59.614,65.710,75.184,87.884,100.330,113.030,138.430,163.830};
 DATA[4]=new Mark[pipe.length];for(int i=0;i<pipe.length;i++){double pitch=i<2?0.907:i<4?1.337:i<8?1.814:2.309;DATA[4][i]=new Mark(dia[i],"G "+pipe[i],"Наружный Ø "+trim(dia[i])+" мм · шаг "+trim(pitch)+" мм",true);}
 double[] bolts={1,1.2,1.4,1.6,2,2.5,3,3.5,4,5,6,7,8,10,12,14,16,18,20,22,24,27,30,33,36};DATA[5]=new Mark[bolts.length];for(int i=0;i<bolts.length;i++)DATA[5][i]=new Mark(bolts[i],"Ø "+trim(bolts[i])+" мм","Номинальный диаметр стержня",true);
 }
 static Mark nearest(int cat,double mm){Mark best=null;for(Mark m:DATA[cat])if(best==null||Math.abs(m.mm-mm)<Math.abs(best.mm-mm))best=m;return best;}
 static double snap(int cat,double mm,double step){if(cat==0)return Math.round(mm/step)*step;Mark m=nearest(cat,mm);return m==null||mm<m.mm/2?0:m.mm;}
 static double boundedSnap(int cat,double mm,double step,double max){double nearest=snap(cat,mm,step);if(nearest<=max)return Math.max(0,nearest);return cat==0?Math.floor(max/step)*step:next(cat,max+1e-7,step,false);}
 static double next(int cat,double mm,double step,boolean up){if(cat==0)return (up?Math.floor(mm/step+1e-7)+1:Math.ceil(mm/step-1e-7)-1)*step;double result=up?Double.POSITIVE_INFINITY:0;for(Mark m:DATA[cat])if(up&&m.mm>mm+1e-7)result=Math.min(result,m.mm);else if(!up&&m.mm<mm-1e-7)result=Math.max(result,m.mm);return Double.isFinite(result)?result:mm;}
 // Directional arrow nudge: actual x coordinate, independent of marker identity/order.
 static double nudge(double a,double b,int active,boolean right,boolean single,boolean snap,int cat,double step,double max){
  double x=active==0?a:b,result=snap?next(cat,x,step,right):x+(right?.1:-.1);
  if(snap&&(result<0||result>max))return x;
  return Measure.clamp(result,0,max);
 }
 // Compare final representable pixel coordinates, not double millimetre noise.
 static float nudgePx(float x,double ppm,boolean right,boolean snap,int cat,double step,float max){
  return nudgePx(x,ppm,right,snap,cat,step,max,.1);
 }
 static float nudgePx(float x,double ppm,boolean right,boolean snap,int cat,double step,float max,double freeStep){
  if(!snap){double delta=cat==0?freeStep:.1;return (float)Measure.clamp(x+(right?delta:-delta)*ppm,0,max);}
  float tol=Math.max(Math.ulp(x)*2,.00001f);
  if(cat==0){double pos=x/(ppm*step);long n=right?(long)Math.floor(pos)+1:(long)Math.ceil(pos)-1;
   for(int k=0;k<3;k++,n+=right?1:-1){if(n<0)return x;float y=(float)(n*step*ppm);if(y>max)return x;if(right?y>x+tol:y<x-tol)return y;}
  }else if(right){for(Mark m:DATA[cat]){float y=(float)(m.mm*ppm);if(y>x+tol&&y<=max)return y;}}
  else{for(int i=DATA[cat].length-1;i>=0;i--){float y=(float)(DATA[cat][i].mm*ppm);if(y<x-tol&&y<=max)return y;}if(x>tol)return 0;}
  return x;
 }
 static final class StripCell{
  final int index;final float center,width,height,cellWidth;
  StripCell(int i,float c,float w,float h,float cw){index=i;center=c;width=w;height=h;cellWidth=cw;}
 }
 static final class Strip{
  final StripCell[] cells;final float length;
  Strip(StripCell[] cs,float len){cells=cs;length=len;}
  float maxScroll(float w){return Math.max(0,length-w);}
  float maxVisibleHeight(float off,float w){float high=0;for(StripCell c:cells)if(c.center+c.cellWidth/2>=off&&c.center-c.cellWidth/2<=off+w)high=Math.max(high,c.height);return high;}
 }
 static Strip strip(int cat,double ppm,float gap,float minCell,float padding){
  Mark[] m=DATA[cat];StripCell[] cells=new StripCell[m.length];float x=padding;
  for(int i=0;i<m.length;i++){float width=(float)(m[i].mm*ppm),height=m[i].circle?width:(float)(2*m[i].mm*ppm/Math.sqrt(3));float cell=Math.max(width,minCell);cells[i]=new StripCell(i,x+cell/2,width,height,cell);x+=cell+(i+1<m.length?gap:0);}
  return new Strip(cells,x+padding);
 }
 static float[] overflow(float w,float h,float u,float anchorX,float anchorY,boolean mirror,float progress){
  float width=Math.min(172*u,w-8*u),half=Math.min(19*u,Math.max(4*u,(h-104*u)/5)),gap=8*u;
  float x=(float)Measure.clamp(anchorX,width/2+4*u,w-width/2-4*u),dir=mirror?1:-1;
  float near=anchorY+dir*(23*u+gap+half),far=near+dir*(2*half+gap);
  near=(float)Measure.clamp(near,half+4*u,h-half-4*u);far=(float)Measure.clamp(far,half+4*u,h-half-4*u);
  float t=(float)Measure.clamp(progress,0,1);
  return new float[]{x,width,half,anchorY+(far-anchorY)*t,anchorY+(near-anchorY)*t};
 }
 static final class ArrowLayout {
  final float[] centers; final float left,right,y,half,drawHalf,handleHalf,gap; final boolean stagger;
  ArrowLayout(float[] c,float l,float r,float y,float half,float drawHalf,float hh,float gap,boolean stagger){centers=c;left=l;right=r;this.y=y;this.half=half;this.drawHalf=drawHalf;handleHalf=hh;this.gap=gap;this.stagger=stagger;}
 }
 static ArrowLayout arrows(float w,float h,float a,float b,int active,boolean single,float u,float dp,boolean mirror){
  float hh=Math.max(29*u,24*dp), ah=Math.max(23*u,24*dp),gap=Math.max(8*u,6*dp),margin=2*u;
  // For severely constrained windows scale only visual hit geometry, never measurement.
  float limit=w/9f;if(hh>limit||ah>limit){hh=Math.min(hh,limit);ah=Math.min(ah,limit);gap=Math.min(gap,limit/3);}
  float drawHalf=Math.min(ah,22*u);
  float y=mirror?112*u:h-112*u, d=hh+gap+ah, outer=d+ah+margin, sep=d+ah+gap+hh;
  float[] c=single?new float[]{0,(float)Measure.clamp(b,hh,w-hh)}:Measure.handles(w,a,b,hh,gap);
  boolean left=!single&&(a<b||a==b)&&active==0||!single&&a>b&&active==1;
  float actual=active==0?a:b;
  if(ah<=37*u&&(single&&w>=2*outer ||!single&&w>=outer+sep+hh+margin)){
   float lo=outer,hi=w-outer;
   if(!single){if(left)hi=Math.min(hi,w-hh-margin-sep);else lo=Math.max(lo,hh+margin+sep);}
   if(hi>=lo){
    float otherActual=active==0?b:a;float deficit=single?0:Math.max(0,sep-Math.abs(actual-otherActual));
    float x=(float)Measure.clamp(actual+(left?-1:1)*deficit/2,lo,hi);
    c[active]=x;
    if(!single){float other=active==0?b:a;c[1-active]=(float)(left?Measure.clamp(other,x+sep,w-hh-margin):Measure.clamp(other,hh+margin,x-sep));}
    return new ArrowLayout(c,x-d,x+d,y,ah,drawHalf,hh,gap,false);
   }
  }
  // Compact fallback: pair one each side, vertically toward ruler, away from toolbar.
  float x=(float)Measure.clamp(c[active],2*ah+gap+margin,w-2*ah-gap-margin);
  float yy=y+(mirror?1:-1)*(hh+gap+ah);
  yy=(float)Measure.clamp(yy,ah,h-ah);
  return new ArrowLayout(c,x-ah-gap/2,x+ah+gap/2,yy,ah,drawHalf,hh,gap,true);
 }
 static double hexRadius(double af){return af/Math.sqrt(3);}
}
