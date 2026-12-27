package ru.jeronimo701.evoruler;
public class SpecialTest{
 static void eq(double a,double b){if(Math.abs(a-b)>1e-7)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
 eq(Special.nearest(4,20.96).mm,20.955);eq(Special.nearest(2,6.35).mm,6.35);eq(Special.nearest(3,1.27).mm,1.27);eq(Special.hexRadius(10)*Math.sqrt(3),10);
 eq(Special.nudge(3,8,0,true,false,false,0,1,100),3.1);eq(Special.nudge(3,8,0,false,false,false,0,1,100),2.9);
 eq(Special.nudge(8,3,0,true,false,false,0,1,100),8.1);eq(Special.nudge(8,3,1,true,false,false,0,1,100),3.1);
 eq(Special.nudge(3,3,0,false,false,false,0,1,100),2.9);eq(Special.nudge(3,3,1,true,false,false,0,1,100),3.1);
 eq(Special.nudge(0,8,1,true,true,false,0,1,100),8.1);eq(Special.nudge(0,0,1,false,true,false,0,1,100),0);
 eq(Special.nudge(3,8,0,true,false,true,0,1,100),4);eq(Special.nudge(3,8,1,false,false,true,0,1,100),7);
 eq(Special.nudge(3,3.5,0,true,false,true,0,1,100),4);eq(Special.nudge(0,100,1,true,false,true,0,1,100),100);
 if(!Measure.metric(53,true).equals("5,3 см")||!Measure.metric(53.5,true).equals("5,4 см")||!Measure.metric(59.96,true).equals("6,0 см")||!Measure.metric(-.1,true).equals("0,0 см")||!Measure.metric(53,false).equals("53,0 мм"))throw new AssertionError("metric");
 eq(Special.snap(0,12.4,1),12);eq(Special.boundedSnap(0,9.8,1,9.9),9);eq(Special.boundedSnap(4,21,1,20),16.662);eq(Special.snap(1,9.7,1),10);eq(Special.next(1,10,1,true),11);eq(Special.next(1,10,1,false),9);
 for(int cat=1;cat<=5;cat++){double last=-1;for(Special.Mark m:Special.DATA[cat]){if(!Double.isFinite(m.mm)||m.mm<=0||m.mm<last)throw new AssertionError("order");last=m.mm;}}
 if(Special.normalizeScale(3)!=0||Special.normalizeScale(4)!=4||Special.SCALE_IDS.length!=4||Special.normalizeScale(6)!=0||Special.normalizeScale(7)!=0||Special.DATA[3].length<20)throw new AssertionError("scale migration");
 int count=0;for(int[] wh:new int[][]{{2048,914},{1800,810},{1800,1500},{900,450},{450,450},{360,240},{1080,2400}})for(float dp:new float[]{1,2,2.75f,3,4})for(int aa=0;aa<=wh[0];aa+=Math.max(1,wh[0]/25))for(int bb=0;bb<=wh[0];bb+=Math.max(1,wh[0]/25))for(int active=0;active<2;active++)for(boolean mirror:new boolean[]{false,true})for(boolean single:new boolean[]{false,true}){
 if(single&&active==0)continue;float w=wh[0],h=wh[1],u=Math.min(w/900,h/450);
 Special.ArrowLayout m=Special.arrows(w,h,aa,bb,active,single,u,dp,mirror);
 if(m.left-m.half<-.01||m.right+m.half>w+.01||m.y-m.half<-.01||m.y+m.half>h+.01||m.right-m.left<2*m.half-.01)throw new AssertionError("arrow bounds "+w+" "+h);
 float hy=mirror?112*u:h-112*u;
 if(!m.stagger&&!(m.left<m.centers[active]&&m.centers[active]<m.right))throw new AssertionError("not triplet");
 for(int i=0;i<2;i++){if(single&&i==0)continue;float cx=m.centers[i];
 if(Math.abs(m.y-hy)<m.half+m.handleHalf-.01 &&(Math.abs(m.left-cx)<m.half+m.handleHalf-.01||Math.abs(m.right-cx)<m.half+m.handleHalf-.01))throw new AssertionError("handle overlap "+w+" "+h+" "+dp);
 }
 count++;
 }
 int overlayCases=0;for(int[] wh:new int[][]{{2048,914},{1800,810},{1800,1500},{900,450},{450,450},{360,240}})for(boolean mirror:new boolean[]{false,true})for(float anchor:new float[]{wh[0]*.1f,wh[0]*.5f,wh[0]*.95f}){
 float w=wh[0],h=wh[1],u=Math.min(w/900,h/450),y=mirror?50*u:h-50*u;
 float[] fin=Special.overflow(w,h,u,anchor,y,mirror,1);
 if(fin[0]-fin[1]/2<0||fin[0]+fin[1]/2>w||Math.min(fin[3],fin[4])-fin[2]<0||Math.max(fin[3],fin[4])+fin[2]>h||Math.abs(fin[3]-fin[4])<2*fin[2]||Math.abs(fin[4]-y)<fin[2]+23*u)throw new AssertionError("overflow bounds");
 float[] start=Special.overflow(w,h,u,anchor,y,mirror,0);if(start[3]!=y||start[4]!=y)throw new AssertionError("origin");
 if(mirror?!(fin[3]>fin[4]&&fin[4]>y):!(fin[3]<fin[4]&&fin[4]<y))throw new AssertionError("direction");overlayCases++;
 }
 System.out.println("PASS: "+overlayCases+" vertical overflow layouts");
 int stripCases=0,tickCases=0;
 for(int cat=1;cat<=5;cat++)for(int[] wh:new int[][]{{2048,914},{1800,810},{1800,1500},{900,450},{450,450},{360,240}})for(double ppm:new double[]{1,6.3,12,16,17.493,24,50,100}){
  float w=wh[0],h=wh[1],u=Math.min(w/900,h/450),gap=16*u,min=64*u;
  Special.Strip strip=Special.strip(cat,ppm,gap,min,12*u);float last=0;
  if(strip.cells.length!=Special.DATA[cat].length)throw new AssertionError("missing shape");
  for(Special.StripCell cell:strip.cells){Special.Mark m=Special.DATA[cat][cell.index];float left=cell.center-cell.cellWidth/2,right=cell.center+cell.cellWidth/2;
   if(left<last-.03||right>strip.length+.03||Math.abs(cell.width-m.mm*ppm)>.02||Math.abs(cell.height-m.mm*ppm*(m.circle?1:2/Math.sqrt(3)))>.02)throw new AssertionError("strip spacing/scale");
   float offset=(float)Measure.clamp(cell.center-w/2,0,strip.maxScroll(w));if(cell.center<offset-.03||cell.center>offset+w+.03)throw new AssertionError("shape not reachable");
   if(strip.maxVisibleHeight(offset,w)<cell.height-.03)throw new AssertionError("visible max");
   last=right+gap;
  }
  stripCases++;
 }
 // Regress float-rounded magnetic positions across all ordinary grids and special scales.
 for(double ppm:new double[]{1,6.3,10.05,12,15.75,17.493,18.75,24,50,100})for(double step:new double[]{1,25.4/8,25.4/16,25.4/32}){
  float max=100000;
  for(int n=1;n<100;n++){float x=(float)(n*step*ppm),r=Special.nudgePx(x,ppm,true,true,0,step,max),l=Special.nudgePx(x,ppm,false,true,0,step,max);
   if(r!=(float)((n+1)*step*ppm)||l!=(float)((n-1)*step*ppm))throw new AssertionError("grid stuck "+ppm+" "+step+" "+n+" x="+x+" l="+l+" r="+r);
   if(Special.nudgePx(r,ppm,false,true,0,step,max)!=x||Special.nudgePx(l,ppm,true,true,0,step,max)!=x)throw new AssertionError("grid drift");
   tickCases++;
  }
 }
 for(int cat=1;cat<=4;cat++)for(double ppm:new double[]{1,6.3,10.05,12,15.75,17.493,18.75,24,50,100}){
  java.util.TreeSet<Float> ticks=new java.util.TreeSet<>();ticks.add(0f);for(Special.Mark m:Special.DATA[cat])ticks.add((float)(m.mm*ppm));Float[] arr=ticks.toArray(new Float[0]);
  for(int i=1;i<arr.length;i++){float x=arr[i],l=Special.nudgePx(x,ppm,false,true,cat,1,20000),r=Special.nudgePx(x,ppm,true,true,cat,1,20000);if(l!=arr[i-1]||r!=(i+1<arr.length?arr[i+1]:x))throw new AssertionError("special stuck "+cat+" "+i);tickCases++;}
 }
 System.out.println("PASS: "+stripCases+" continuous strip cases, "+tickCases+" exact magnetic tick pairs");
 System.out.println("PASS: size tables, literal arrows, cm format, magnet tick, "+count+" arrow hit layouts");
 }
}
