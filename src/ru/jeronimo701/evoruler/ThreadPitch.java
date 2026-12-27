package ru.jeronimo701.evoruler;

/** Screen thread-pitch comparison, not a calibrated thread-profile or diameter gauge. */
final class ThreadPitch {
 static final int METRIC=6,INCH=7;
 static final double MIN_SAMPLE_MM=30;
 static int restoredTemplate(int oldScale,int savedTemplate){return is(savedTemplate)?savedTemplate:is(oldScale)?oldScale:0;}
 static int restoredScale(int oldScale,int oldReturn){return Special.normalizeScale(is(oldScale)?oldReturn:oldScale);}
 static final double[] MM={.25,.3,.35,.4,.45,.5,.6,.7,.75,.8,.9,1,1.25,1.5,1.75,2,2.5,3,3.5,4,4.5,5,5.5,6};
 static final double[] TPI={84,80,76,72,68,64,60,56,52,48,44,42,40,38,36,34,32,30,28,27,26,25,24,22,20,19,18,16,15,14,13,12,11.5,11,10,9,8,7,6,5.5,5,4.5,4};
 static boolean is(int category){return category==METRIC||category==INCH;}
 static final class Sample {
  final double marked,pitch;final int intervals;final double cellLeft,cellWidth,first,span,depth;
  Sample(double m,double p,int n,double left,double cell,double x,double s,double y){marked=m;pitch=p;intervals=n;cellLeft=left;cellWidth=cell;first=x;span=s;depth=y;}
  double crest(int i,double ppm){return first+i*pitch*ppm;}
  double peakSpacing(double ppm){return pitch*ppm;}
  String label(boolean metric){return Special.trim(marked)+(metric?" мм":" TPI");}
 }
 static final class Strip {
  final Sample[] samples;final double length,ppm;
  Strip(Sample[] s,double len,double scale){samples=s;length=len;ppm=scale;}
  double maxScroll(double width){return Math.max(0,length-width);}
  double clampScroll(double v,double width){return Measure.clamp(v,0,maxScroll(width));}
  int firstVisible(double off){for(int i=0;i<samples.length;i++)if(samples[i].cellLeft+samples[i].cellWidth>off)return i;return samples.length-1;}
  int lastVisible(double off,double width){int at=firstVisible(off);for(int i=at;i<samples.length&&samples[i].cellLeft<off+width;i++)at=i;return at;}
 }
 static Strip build(boolean metric,double ppm,double ui){
  double[] data=metric?MM:TPI;Sample[] out=new Sample[data.length];double x=5*ui,gap=15*ui,minLabel=72*ui;
  for(int i=0;i<data.length;i++){double p=metric?data[i]:25.4/data[i];int n=Math.max(6,(int)Math.ceil(MIN_SAMPLE_MM/p));
   double span=n*p*ppm,cell=Math.max(span,minLabel),first=x+(cell-span)/2;
   double depth=p*ppm*.48;
   out[i]=new Sample(data[i],p,n,x,cell,first,span,depth);x+=cell+(i+1<data.length?gap:0);
  }
  return new Strip(out,x+5*ui,ppm);
 }
 static double y(boolean mirror,double screenHeight,double distance){return mirror?screenHeight-distance:distance;}
 static boolean labelVisible(Sample s,double off,double width){double center=s.cellLeft+s.cellWidth/2-off;return center>=0&&center<=width;}
}
