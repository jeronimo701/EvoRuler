package ru.jeronimo701.evoruler;
public class SurfaceTurnTest{
 static void eq(double a,double b){if(!Double.isFinite(a)||Math.abs(a-b)>1e-6)throw new AssertionError(a+" != "+b);}
 static void yes(boolean b,String s){if(!b)throw new AssertionError(s);}
 static double[] q(double[] a,double n){return AngleMath.axis(a,Math.toRadians(n));}
 static double[] mul(double[] a,double[] b){return AngleMath.mul(a,b);}
 public static void main(String[] args){
 double[] x={1,0,0},y={0,1,0},z={0,0,1},id={1,0,0,0};
 AngleMath.SurfaceTurn t=new AngleMath.SurfaceTurn();
 yes(t.zero(id,true,z),"capture");t.update(q(x,.6));t.update(mul(q(y,90),q(x,.6)));eq(t.value,90);yes(t.valid,"micro-motion no rejection");
 int n=0;
 for(double[] face:new double[][]{x,y,z})for(double[] ref:new double[][]{id,q(new double[]{1,2,3},40)})for(int direction:new int[]{-1,1})for(double spin:new double[]{0,30,90,180,-70})for(double angle:new double[]{0,.6,30,87,90,179,180}){
  double[] normal=AngleMath.rotate(ref,face),axis=LevelMath.unit(LevelMath.cross(normal,new double[]{1,1,1}));yes(t.zero(ref,true,face),"capture face");
  double[] cur=mul(mul(q(axis,direction*angle),ref),q(face,spin));
  t.update(cur);eq(t.value,angle);yes(t.valid,"surface");for(int i=0;i<4;i++)cur[i]*=-1;t.update(cur);eq(t.value,angle);n++;
 }
 yes(t.zero(id,false,z),"table zero");for(int a=0;a<=400;a++){t.update(mul(q(z,a),q(x,20)));eq(t.value,a);yes(t.valid&&t.approx,"projected turn");}
 for(int a=399;a>=-400;a--){t.update(q(z,a));eq(t.value,a);yes(t.valid&&!t.approx,"reverse");}
 t.update(q(y,90));yes(!t.valid&&t.headingLost,"horizontal projection degeneracy");
 t.update(id);yes(!t.valid,"recapture required");
 yes(t.zero(id,false,z),"recapture");t.update(q(z,87));eq(t.value,87);t.update(null);yes(!t.valid,"invalid sample");
 yes(!t.zero(null,true,z)&&!t.active(),"no sensor");
 int layouts=0;
 for(int[] wh:new int[][]{{2048,914},{1961,1884},{1884,1961},{900,450},{360,240},{450,450},{2400,1080},{2360,2200}})
 for(boolean lower:new boolean[]{false,true})for(int count:new int[]{2,3}){
  float w=wh[0],h=wh[1];InstrumentLayout g=new InstrumentLayout(w,h,lower,count);
  yes(g.left>=0&&g.left+count*g.width+(count-1)*g.gap<=w+.01,"header bounds");
  yes(g.contentTop>g.top+g.buttonHeight&&h-g.contentTop>0,"workspace");
  float sy=Math.min(w/900,(h-g.contentTop)/450), cy=h-50*sy;
  yes(cy-23*sy>g.contentTop&&cy+23*sy<h,"toolbar");
  if(lower)yes(g.top>h/2,"crease");layouts++;
 }
 System.out.println("PASS: "+n+" normal/cross-axis/spin/contact cases, 1201 signed heading updates, degeneracy, missing data, "+layouts+" instrument layouts");
 }
}
