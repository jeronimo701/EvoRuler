package ru.jeronimo701.evoruler;
public class HingeModeTest{
 static void yes(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
 int cases=0;
 for(boolean sensor:new boolean[]{false,true})for(boolean data:new boolean[]{false,true})for(int mode:new int[]{-1,0,1,2,3}){
 boolean visible=sensor&&mode!=2&&(data||mode==1);
 yes(HingeMode.visible(sensor,data,mode)==visible,"visibility");
 yes(HingeMode.settings(sensor)==sensor,"settings");
 yes(HingeMode.listens(sensor,mode)==(sensor&&mode!=2),"subscription");
 yes(HingeMode.instrument(2,sensor,data,mode)==(visible?2:0),"fallback");
 yes(HingeMode.instrument(1,sensor,data,mode)==1,"angle retained");
 for(int[] wh:new int[][]{{2048,914},{1961,1884},{1884,1961},{360,240},{900,450},{2400,1080}})
 for(boolean lower:new boolean[]{false,true}){
 InstrumentLayout g=new InstrumentLayout(wh[0],wh[1],lower,HingeMode.count(sensor,data,mode));
 float end=g.left+g.width*g.count+(g.count-1)*g.gap;
 yes(g.count==(visible?3:2),"no gap");
 yes(Math.abs(g.left-(wh[0]-end))<.001,"centered");
 cases++;
 }
 }
 System.out.println("PASS "+cases+" hinge setting/sensor/display layout cases");
 }
}
