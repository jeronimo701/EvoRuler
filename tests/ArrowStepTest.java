package ru.jeronimo701.evoruler;

public class ArrowStepTest {
 static void near(double actual,double expected,double tolerance){
  if(Math.abs(actual-expected)>tolerance)throw new AssertionError(actual+" != "+expected);
 }
 public static void main(String[] args){
  int cases=0;
  for(int den:new int[]{8,16,32})for(int unit=0;unit<4;unit++){
   double wanted=unit==0?.1:unit==1?1:unit==2?2.54:25.4/den;
   double free=Measure.arrowStep(unit,den),grid=unit<2?1:25.4/den;
   near(free,wanted,1e-12);
   for(double ppm:new double[]{1,1.575,4.326,6.3,8.765,17.493,25.4,59.055,100}){
    for(int width:new int[]{450,900,2048,2400,4000}){
     float max=width-1;
     // Each arrow changes only the selected continuous position, independent of marker ordering.
     for(float x:new float[]{0,0.001f,1,Math.min(30,max),max*.3f,max*.5f,max-1,max-.001f,max}){
      for(boolean right:new boolean[]{true,false}){
       float y=Special.nudgePx(x,ppm,right,false,0,grid,max,free);
       near(y,Measure.clamp(x+(right?1:-1)*wanted*ppm,0,max),Math.ulp(y)*2+1e-6);
       if(x<(right?max:Float.POSITIVE_INFINITY)&&x>(right?-1:0)&&!(right?y>x:y<x))throw new AssertionError("stuck");
       // Historical free step on the unaffected special scales.
       for(int cat:new int[]{1,2,4}){
        float old=Special.nudgePx(x,ppm,right,false,cat,grid,max);
        if(old!=Special.nudgePx(x,ppm,right,false,cat,grid,max,free))throw new AssertionError("changed special");
       }
       // Existing magnet stays exactly on visible tick.
       float old=Special.nudgePx(x,ppm,right,true,0,grid,max);
       if(old!=Special.nudgePx(x,ppm,right,true,0,grid,max,free))throw new AssertionError("changed magnet");
       cases++;
      }
     }
     // A run of increments/reverse across display rounding boundaries.
     float x=(float)(max*.15),start=x; int count=Math.min(30,(int)((max-x)/(wanted*ppm)));
     for(int n=0;n<count;n++)x=Special.nudgePx(x,ppm,true,false,0,grid,max,free);
     near(x,start+count*wanted*ppm,Math.ulp(x)*(count+2)+1e-5);
     for(int n=0;n<count;n++)x=Special.nudgePx(x,ppm,false,false,0,grid,max,free);
     near(x,start,Math.ulp(max)*(2*count+2)+1e-5);
    }
   }
  }
  System.out.println("PASS: "+cases+" directional arrow cases, all units/denominators, calibrated densities, bounds, old magnet and special scales");
 }
}
