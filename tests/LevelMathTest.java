package ru.jeronimo701.evoruler;
public class LevelMathTest{
 static void eq(double a,double b){if(!Double.isFinite(a)||Math.abs(a-b)>1e-6)throw new AssertionError(a+" != "+b);}
 static void yes(boolean a,String msg){if(!a)throw new AssertionError(msg);}
 static double[] tilt(int mode,int side,double angle){double r=Math.toRadians(angle),s=Math.sin(r),c=Math.cos(r)*side;switch(mode){case LevelMath.FLAT:return new double[]{s,0,c};case LevelMath.HORIZONTAL:return new double[]{s,c,0};default:return new double[]{c,s,0};}}
 public static void main(String[] args){
  int count=0;for(int mode=0;mode<3;mode++)for(int side:new int[]{-1,1})for(int ref=-30;ref<=30;ref+=5)for(int t=-45;t<=45;t+=5){
   double[] g=tilt(mode,side,t),cal=tilt(mode,side,ref);LevelMath.Reading r=LevelMath.reading(mode,g,cal);
   eq(r.primary,t-ref);eq(r.change,Math.abs(t-ref));yes(r.centered==(t==ref),"zero tolerance");count++;
  }
  for(int side:new int[]{-1,1}){LevelMath.Reading a=LevelMath.reading(LevelMath.FLAT,tilt(0,side,20),tilt(0,side,5));eq(a.primary,15);eq(a.change,15);eq(LevelMath.reading(1,tilt(1,side,-5),tilt(1,side,20)).primary,-25);}
  // On opposite face, do not display a green zero.
  yes(!LevelMath.reading(0,new double[]{0,0,-1},new double[]{0,0,1}).centered,"antipodal");
  double[] v={1,2,3};for(int r=0;r<4;r++){double[] mapped=LevelMath.oriented(v,r);double[] back=LevelMath.oriented(mapped,(4-r)%4);for(int i=0;i<3;i++)eq(v[i],back[i]);eq(LevelMath.norm(v),LevelMath.norm(mapped));}
  double[] t=LevelMath.oriented(v,1);eq(t[0],-2);eq(t[1],1);eq(t[2],3);
  LevelMath.Auto a=new LevelMath.Auto();double[] horizontal={0,9.81,0},flat={0,0,9.81},vertical={9.81,0,0},ambiguous={0,7,7};
  yes(a.update(horizontal,0,true)==0,"debounce start");yes(a.update(horizontal,139,true)==0,"debounce pending");yes(a.update(horizontal,140,true)==1,"horizontal");yes(a.update(ambiguous,1000,true)==1,"hysteresis");
  yes(a.update(vertical,1100,false)==1,"moving");yes(a.update(vertical,1200,true)==1,"vertical start");yes(a.update(vertical,1340,true)==2,"vertical");yes(a.update(flat,1600,true)==2,"flat start");yes(a.update(ambiguous,1700,true)==2,"interrupt");yes(a.update(flat,2000,true)==2,"restart");yes(a.update(flat,2140,true)==0,"flat");
  LevelMath.Motion m=new LevelMath.Motion();yes(m.sample(new double[]{0,0,9.81},1),"first");yes(!m.quiet,"first not stable");for(int i=1;i<=8;i++)m.sample(new double[]{0,0,9.81},1+i*50);yes(m.quiet,"rest");m.sample(new double[]{7,0,7},451);yes(!m.quiet,"moving tilt");yes(!m.sample(new double[]{0,0,2},501),"invalid magnitude");yes(!m.quiet,"invalid not stable");m.movement(900);yes(!m.quiet,"linear movement");
  java.util.HashSet<String> keys=new java.util.HashSet<>();for(String profile:new String[]{"outer","inner"})for(int r=0;r<4;r++)for(int mode=0;mode<3;mode++)for(int side:new int[]{-1,1})yes(keys.add(LevelMath.key(profile,r,mode,side)),"calibration key alias");
  int geoCount=0;for(int[] wh:new int[][]{{2048,914},{1800,810},{1800,1500},{900,450},{450,450},{360,240},{2400,1080},{2360,2200}})for(int mode=0;mode<3;mode++){float w=wh[0],h=wh[1],u=Math.min(w/900,h/450);LevelMath.Geometry g=LevelMath.geometry(mode,w,h,u);float hw=mode==0?g.radius:mode==1?g.vialHalf:g.vialThin,hh=mode==0?g.radius:mode==1?g.vialThin:g.vialHalf;
   yes(g.cx-hw>=0&&g.cx+hw<=w&&g.cy-hh>60*u&&g.cy+hh<h-80*u,"level bounds");if(mode!=1)yes(g.cx+hw<g.readX-90*u,"readout spacing");geoCount++;
  }
  System.out.println("PASS: "+count+" calibrated known angles, 48 independent posture/side/rotation/profile keys, auto hysteresis, motion rejection, screen rotation, "+geoCount+" level layouts");
 }
}
