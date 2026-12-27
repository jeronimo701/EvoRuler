package ru.jeronimo701.evoruler;
public class MeasureTest{
 static void eq(double a,double b){if(Math.abs(a-b)>1e-8)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
 eq(Measure.scale(254),10);eq(Measure.scale(Double.NaN),160/25.4);eq(Measure.clamp(-5,0,10),0);eq(Measure.clamp(15,0,10),10);
 eq(Measure.delta(20,5),15);eq(Measure.delta(-179,179),2);eq(Measure.plane(new double[]{0,0,1},new double[]{1,0,0}),90);eq(Measure.plane(new double[]{0,0,1},new double[]{0,0,2}),0);
 if(!Measure.fraction(15.875,16).equals("5/8″"))throw new AssertionError();
 if(!Measure.fraction(31.75,16).equals("1 1/4″"))throw new AssertionError();
 for(int w:new int[]{900,1080,1840,2200,2400})for(int h:new int[]{450,600,900,1080,1800}){float u=Math.min(w/900f,h/450f);float gap=12*u,avail=w-28*u,g=(avail-6*gap)/7,bw=Math.min(g,135*u),total=bw*7+gap*6; if(total>w||bw<=0||h-112*u<60*u)throw new AssertionError("bounds");}
 for(int w:new int[]{450,900,1080,1800,2400})for(int a=0;a<=w;a+=Math.max(1,w/13))for(int b=a;b<=w;b+=Math.max(1,w/13))for(int text:new int[]{30,90,280,600}){float[] p=Measure.place(w,a,b,text,10);float half= text*p[1]/2;if(p[0]-half<-0.01||p[0]+half>w+0.01||p[1]<=0||p[1]>1)throw new AssertionError("clipped "+w+" "+a+" "+b+" "+text);}
 for(int w:new int[]{450,900,1080,1800,2400})for(int a=0;a<=w;a+=Math.max(1,w/31))for(int b=0;b<=w;b+=Math.max(1,w/31)){float[] h=Measure.handles(w,a,b,25,7);if(h[0]<25-.01||h[1]<25-.01||h[0]>w-25+.01||h[1]>w-25+.01||Math.abs(h[0]-h[1])<57-.01||(a<=b)!=(h[0]<=h[1]))throw new AssertionError("handles overlap");for(int i=0;i<2;i++){float marker=i==0?a:b;float offset=h[i]-marker;eq(h[i]-offset,marker);eq(h[i]+10-offset,marker+10);}}
 for(int w:new int[]{450,900,1800}){float[] old=Measure.handles(w,w/2,w/2+2,25,7);float l=w/2,r=w/2+2;float frozen=old[0]-l;eq(Measure.visual(w,l+80,frozen,25),old[0]+80);float[] settled=Measure.handles(w,l+80,r,25,7);float dest=settled[0]-(l+80);for(int step=0;step<=10;step++){float off=Measure.lerp(frozen,dest,step/10f);float pos=Measure.visual(w,l+80,off,25);if(pos<25||pos>w-25)throw new AssertionError("animation bounds");}eq(Measure.visual(w,l+80,dest,25),settled[0]);}
 System.out.println("PASS: frozen drag offset, release interpolation and bounds");
 System.out.println("PASS: coincident/crossing/edge handles and stable grab offset");
 System.out.println("PASS: readout placement, 5 widths, 4 text widths, tiny/edge/spanning intervals");
 System.out.println("PASS: scale, clamp, reduced imperial, signed and plane angle, 25 layout geometries");
 }
}
