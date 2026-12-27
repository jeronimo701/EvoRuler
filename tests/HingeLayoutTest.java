package ru.jeronimo701.evoruler;
public class HingeLayoutTest{
 static void yes(boolean v,String s){if(!v)throw new AssertionError(s);}
 public static void main(String[] args){
 int count=0;
 for(int[] wh:new int[][]{{1961,1884},{2048,1884},{1884,1961},{2156,2344},{2360,2200},{1800,1500},{2048,914},{1800,810},{1200,540},{360,240},{900,450}})
 for(float d:new float[]{1,2,2.75f,3.5f,4})for(boolean proven:new boolean[]{false,true}){
 float w=wh[0],h=wh[1];boolean lower=HingeLayout.lower(proven,w,h,d);HingeLayout g=new HingeLayout(lower,w,h);
 if(!proven)yes(!lower,"no hinge");
 if(w/h>1.5f)yes(!lower,"outer screen");
 yes(g.len>0,"positive segment");
 yes(g.top+40*g.u-27*g.u>=g.top,"title");
 yes(g.cy-g.len-7*g.u>=g.top,"diagram upper bound");
 yes(g.cy+g.len+7*g.u<g.buttonY-23*g.u,"diagram lower bound");
 yes(g.readY-60*g.u>=g.top&&g.captionY+16*g.u<g.buttonY-23*g.u,"readout");
 if(lower)yes(g.top>h/2,"crease clearance");
 count++;
 }
 yes(HingeLayout.lower(true,1961,1884,2.75f),"Honor screenshot");
 yes(!HingeLayout.lower(true,2048,914,2.75f),"Honor outer");
 yes(LevelMath.liveLabel(6.25,true,false).equals("≈ +6,3°"),"live data");
 yes(LevelMath.liveLabel(-3.2,true,true).equals("-3,2°"),"stable data");
 yes(LevelMath.liveLabel(0,false,false).equals("–")&&LevelMath.liveLabel(Double.NaN,true,true).equals("–"),"invalid no false data");
 System.out.println("PASS "+count+" hinge layouts with complete lower-half drawing bounds");
 }
}
