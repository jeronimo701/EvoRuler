package ru.jeronimo701.evoruler;
/** Conservative inner-screen heuristic; no hinge position is fabricated on normal/outer screens. */
final class HingeLayout {
 static boolean lower(boolean proven,float w,float h,float density){return proven&&density>0&&w>0&&h>0&&Math.max(w,h)/Math.min(w,h)<=1.5f&&Math.min(w,h)/density>=480;}
 final float top,height,u,cx,cy,len,readX,readY,captionY,buttonY;
 HingeLayout(boolean lower,float w,float h){
  top=lower?h*.5f+Math.min(h*.035f,40*Math.min(w/900f,h/450f)):0;
  height=h-top;u=Math.min(w/900f,height/450f);
  cx=w*.31f;cy=top+height*.56f;
  len=Math.min(126*u,Math.min(height*.20f,Math.min(cy-top-76*u,h-90*u-cy)));
  readX=w*.68f;readY=top+height*.49f;captionY=top+height*.62f;buttonY=h-50*u;
 }
}
