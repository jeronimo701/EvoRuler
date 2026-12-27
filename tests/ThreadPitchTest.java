package ru.jeronimo701.evoruler;
public class ThreadPitchTest{
 static void eq(double a,double b,double e){if(!Double.isFinite(a)||Math.abs(a-b)>e)throw new AssertionError(a+" != "+b);}
 static void yes(boolean ok,String name){if(!ok)throw new AssertionError(name);}
 public static void main(String[] args){
  int cases=0,crests=0,scrolls=0;
  for(boolean metric:new boolean[]{true,false})for(double ppm:new double[]{1,6.3,10,12,15.75,17.493,18.75,24,50,100})
   for(int[] wh:new int[][]{{2048,914},{1800,810},{1800,1500},{900,450},{450,450},{360,240},{2360,2200},{2400,1080}})
    for(boolean mirror:new boolean[]{false,true}){
     double w=wh[0],h=wh[1],u=Math.min(w/900,h/450);ThreadPitch.Strip strip=ThreadPitch.build(metric,ppm,u);double prevEnd=0;
     yes(strip.samples.length==(metric?ThreadPitch.MM.length:ThreadPitch.TPI.length),"all samples");
     for(int i=0;i<strip.samples.length;i++){
      ThreadPitch.Sample s=strip.samples[i];eq(s.pitch,metric?s.marked:25.4/s.marked,1e-10);yes(s.intervals>=6&&s.intervals<=120,"interval count");
      yes(s.cellLeft>=prevEnd&&s.first>=s.cellLeft&&s.first+s.span<=s.cellLeft+s.cellWidth+1e-7,"nonoverlapping groups");prevEnd=s.cellLeft+s.cellWidth;
      eq(s.span,s.intervals*s.pitch*ppm,1e-8);yes(s.span/ppm>=30-1e-8 && s.span/ppm<=38.1+1e-8,"physical length");eq(s.depth,s.pitch*ppm*.48,1e-8);
      double off=strip.clampScroll(s.cellLeft+s.cellWidth/2-w/2,w);yes(s.cellLeft+s.cellWidth/2>=off-.001&&s.cellLeft+s.cellWidth/2<=off+w+.001,"reachable");
      yes(strip.firstVisible(off)<=i&&strip.lastVisible(off,w)>=i,"visible index");
      for(int n=0;n<s.intervals;n++){double c0=s.crest(n,ppm)-off,c1=s.crest(n+1,ppm)-off;eq(c1-c0,s.pitch*ppm,1e-8);
       // Canvas float coordinate error at the screen/nearby visible range.
       if(c0>=-1000&&c1<=w+1000)eq((float)c1-(float)c0,s.pitch*ppm,.001);
       eq(Math.abs(ThreadPitch.y(mirror,h,s.depth)-ThreadPitch.y(mirror,h,0)),s.depth,1e-8);eq(ThreadPitch.y(mirror,h,0),mirror?h:0,1e-8);crests++;
      }
      cases++;
     }
     eq(strip.clampScroll(-10,w),0,0);eq(strip.clampScroll(strip.length+10,w),strip.maxScroll(w),0);
     yes(strip.firstVisible(0)==0&&strip.lastVisible(strip.maxScroll(w),w)==strip.samples.length-1,"end reach");
     for(double off=0;off<=strip.maxScroll(w);off+=Math.max(1,w/7)){int first=strip.firstVisible(off),last=strip.lastVisible(off,w);yes(first>=0&&last>=first&&last<strip.samples.length,"scroll clipping");for(int k=first;k<=last;k++){ThreadPitch.Sample s=strip.samples[k];yes(s.cellLeft+s.cellWidth>=off-.001&&s.cellLeft<=off+w+.001,"visible bounds");}scrolls++;}
    }
  eq(25.4/20,1.27,1e-9);eq(25.4/11.5,2.208695652173913,1e-9);eq(25.4/4,6.35,1e-9);
  yes(Special.normalizeScale(3)==0&&Special.normalizeScale(6)==0&&Special.normalizeScale(7)==0,"stable IDs");
  for(int old:new int[]{0,1,2,3,4,6,7,100})for(int prior:new int[]{0,1,2,3,4,6,7})for(int saved:new int[]{0,6,7,999}){
   eq(ThreadPitch.restoredScale(old,prior),Special.normalizeScale(ThreadPitch.is(old)?prior:old),0);
   eq(ThreadPitch.restoredTemplate(old,saved),ThreadPitch.is(saved)?saved:ThreadPitch.is(old)?old:0,0);
  }
  eq(ThreadPitch.build(true,10,1).samples[0].intervals,120,0);
  eq(ThreadPitch.build(true,10,1).samples[5].intervals,60,0);
  System.out.println("PASS: "+cases+" sample layouts, "+crests+" exact crest intervals, "+scrolls+" clipped viewport positions, both edges, calibrated pitch and stable scale IDs");
 }
}
