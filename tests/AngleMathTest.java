package ru.jeronimo701.evoruler;
public class AngleMathTest{
 static void eq(double a,double b){if(!Double.isFinite(a)||Math.abs(a-b)>1e-5)throw new AssertionError(a+" != "+b);}
 static void yes(boolean b,String s){if(!b)throw new AssertionError(s);}
 static double[] q(double[] axis,double deg){return AngleMath.axis(axis,Math.toRadians(deg));}
 public static void main(String[] args){
  double[] id={1,0,0,0},z={0,0,1},x={1,0,0},y={0,1,0},start=q(new double[]{1,2,3},41);
  int pairs=0;
  for(double[] axis:new double[][]{z,x,y,{1,1,0}})for(double[] ref:new double[][]{id,start})for(int dir:new int[]{-1,1}){
   AngleMath.Turn t=new AngleMath.Turn();t.zero(ref,axis!=z);
   for(int n=1;n<=400;n++){double[] cur=AngleMath.mul(q(axis,n*dir),ref);if(n%2==0)for(int i=0;i<4;i++)cur[i]*=-1;t.update(cur);yes(t.valid,"pure axis");eq(Math.abs(t.value),n);pairs++;}
   for(int n=399;n>=0;n--){t.update(AngleMath.mul(q(axis,n*dir),ref));eq(Math.abs(t.value),n);pairs++;}
  }
  AngleMath.Turn t=new AngleMath.Turn();t.zero(id,false);for(double v:new double[]{0,5,89.7,90,87,180,179,90,0,-10}){t.update(q(z,v));eq(t.value,v);}
  t.update(q(x,45));yes(!t.valid&&t.offPlane>15,"off-plane detection");
  t.zero(id,true);t.update(q(x,-5));t.update(q(x,-87));eq(t.value,-87);eq(Math.abs(t.value)-90,-3);
  eq(AngleMath.unwrap(359,1),361);eq(AngleMath.unwrap(-359,-1),-361);
  double[] gravity={3,4,8};double[] world=AngleMath.rotate(AngleMath.alignGravity(gravity),LevelMath.unit(gravity));eq(world[0],0);eq(world[1],0);eq(world[2],1);
  double[] integrated=id;for(int i=0;i<100;i++)integrated=AngleMath.integrate(integrated,new double[]{0,0,Math.PI/2},.01);double[] end=AngleMath.rotate(integrated,x);eq(end[0],0);eq(end[1],1);yes(AngleMath.integrate(id,z,.5)==null,"gyro gap");
  yes(AngleMath.hingeValid(94,180)&&!AngleMath.hingeValid(Double.NaN,180)&&!AngleMath.hingeValid(181,180),"hinge actual valid only");eq(AngleMath.hingeCorrect(94,4),90);eq(AngleMath.hingeCorrect(180,4),176);eq(AngleMath.hingeCorrect(0,4),0);
  yes(Measure.metric(61.1,true).equals("6,1 см")&&Measure.metric(63,true).equals("6,3 см")&&Measure.metric(61.1,false).equals("61,1 мм"),"format");
  yes(Measure.metric(59.49,true).equals("5,9 см")&&Measure.metric(59.5,true).equals("6,0 см")&&Measure.metric(0,true).equals("0,0 см"),"rounding");
  for(int u=0;u<4;u++)for(int lm=0;lm<2;lm++)for(int li=2;li<4;li++)for(int r=0;r<3;r++){String[] s=Measure.readout(63.1,u,lm,li,16,r);yes(s[0].contains("″")==(r==1||r==2&&u>=2),"primary format");yes((s[1]!=null)==(r==2),"secondary visibility");if(r==2)yes(s[1].contains("″")!=(u>=2),"secondary format");}
  System.out.println("PASS: "+pairs+" quaternion angle steps including sign flips and 360 crossing, planar deviation, gyro gap/integration, hinge validation/calibration, 48 readout combinations");
 }
}
