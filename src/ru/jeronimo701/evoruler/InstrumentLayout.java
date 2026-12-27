package ru.jeronimo701.evoruler;
final class InstrumentLayout {
 final int count;final float u,top,buttonHeight,width,left,gap,contentTop;
 InstrumentLayout(float w,float h,boolean lower,int count){
 this.count=count;float regionTop=lower?new HingeLayout(true,w,h).top:0;
 u=Math.min(w/900f,(h-regionTop)/450f);top=regionTop+8*u;buttonHeight=42*u;gap=8*u;
 width=Math.min(122*u,(w-24*u-(count-1)*gap)/count);left=(w-count*width-(count-1)*gap)/2;contentTop=top+buttonHeight+8*u;
 }
}
