package ru.jeronimo701.evoruler;

/** Quaternions are world-from-device, w,x,y,z. No gravity-only yaw. */
final class AngleMath {
 static double[] unit(double[] q){if(q==null||q.length!=4)return null;double n=0;for(double d:q)n+=d*d;if(!Double.isFinite(n)||n<1e-16)return null;n=Math.sqrt(n);return new double[]{q[0]/n,q[1]/n,q[2]/n,q[3]/n};}
 static double[] mul(double[] a,double[] b){return new double[]{a[0]*b[0]-a[1]*b[1]-a[2]*b[2]-a[3]*b[3],a[0]*b[1]+a[1]*b[0]+a[2]*b[3]-a[3]*b[2],a[0]*b[2]-a[1]*b[3]+a[2]*b[0]+a[3]*b[1],a[0]*b[3]+a[1]*b[2]-a[2]*b[1]+a[3]*b[0]};}
 static double[] inverse(double[] q){return new double[]{q[0],-q[1],-q[2],-q[3]};}
 static double[] axis(double[] axis,double radians){double[] a=LevelMath.unit(axis);if(a==null)return new double[]{1,0,0,0};double s=Math.sin(radians/2);return new double[]{Math.cos(radians/2),a[0]*s,a[1]*s,a[2]*s};}
 static double[] rotate(double[] q,double[] p){double[] v=mul(mul(q,new double[]{0,p[0],p[1],p[2]}),inverse(q));return new double[]{v[1],v[2],v[3]};}
 static double[] alignGravity(double[] gravity){double[] a=LevelMath.unit(gravity);if(a==null)return null;double dot=a[2];if(dot<-.999999)return new double[]{0,1,0,0};return unit(new double[]{1+dot,a[1],-a[0],0});}
 static double[] integrate(double[] q,double[] angularVelocity,double dt){if(q==null||dt<=0||dt>.25||!Double.isFinite(dt))return null;double speed=LevelMath.norm(angularVelocity);if(!Double.isFinite(speed))return null;return speed<1e-10?q.clone():unit(mul(q,axis(angularVelocity,speed*dt)));}
 static double wrap(double a){return ((a+180)%360+360)%360-180;}
 static double unwrap(double old,double wrapped){return old+wrap(wrapped-wrap(old));}
 static final class Turn{
  double[] ref,axis;double value,offPlane;boolean vertical,valid;
  void reset(){ref=axis=null;value=offPlane=0;valid=false;}
  void zero(double[] q,boolean vertical){reset();this.vertical=vertical;ref=unit(q);axis=vertical?null:new double[]{0,0,1};valid=ref!=null;}
  boolean active(){return ref!=null;}
  void update(double[] q){if(ref==null)return;double[] cur=unit(q);if(cur==null){valid=false;return;}double[] d=unit(mul(cur,inverse(ref)));
   double[] usedAxis=axis;
   if(usedAxis==null){double n=Math.hypot(d[1],d[2]);if(n<1e-10){value=0;offPlane=0;valid=true;return;}
    double sign=d[0]<0?-1:1;double[] candidate={d[1]*sign/n,d[2]*sign/n,0};
    // Canonical axis sign from the reference device's world-space basis, not quaternion sign.
    double[] x=rotate(ref,new double[]{1,0,0}),y=rotate(ref,new double[]{0,1,0});double dx=LevelMath.dot(x,candidate),dy=LevelMath.dot(y,candidate);if((Math.abs(dx)>=Math.abs(dy)?dx:dy)<0){candidate[0]*=-1;candidate[1]*=-1;}usedAxis=candidate;if(n>=Math.sin(Math.toRadians(.5)/2))axis=candidate;
   }
   double proj=d[1]*usedAxis[0]+d[2]*usedAxis[1]+d[3]*usedAxis[2],tw=Math.hypot(d[0],proj);
   if(tw<1e-6){valid=false;offPlane=180;return;}
   offPlane=Math.toDegrees(2*Math.acos(Measure.clamp(tw,0,1)));valid=offPlane<=15;
   if(valid)value=unwrap(value,wrap(Math.toDegrees(2*Math.atan2(proj,d[0]))));
  }
 }
 /** Same contact-face normal, or signed horizontal heading projection. */
 static final class SurfaceTurn{
  double[] ref,referenceVector,bodyAxis;double value,offPlane;boolean vertical,valid,approx,headingLost;
  void reset(){ref=referenceVector=bodyAxis=null;value=offPlane=0;valid=approx=headingLost=false;}
  boolean active(){return ref!=null;}
  private double horizontal(double[] v){return Math.hypot(v[0],v[1]);}
  boolean zero(double[] q,boolean vertical,double[] contact){
   reset();this.vertical=vertical;ref=unit(q);if(ref==null)return false;
   if(vertical){bodyAxis=LevelMath.unit(contact);if(bodyAxis==null){reset();return false;}referenceVector=rotate(ref,bodyAxis);}
   else {bodyAxis=new double[]{1,0,0};referenceVector=rotate(ref,bodyAxis);if(horizontal(referenceVector)<.75){bodyAxis=new double[]{0,1,0};referenceVector=rotate(ref,bodyAxis);}if(horizontal(referenceVector)<.35){reset();return false;}}
   update(ref);return valid;
  }
  void update(double[] q){
   if(ref==null)return;double[] cur=unit(q);if(cur==null){valid=false;return;}
   double[] v=rotate(cur,bodyAxis);
   if(vertical){value=LevelMath.angle(referenceVector,v);valid=Double.isFinite(value);approx=false;return;}
   double horizontal=horizontal(v);offPlane=Math.toDegrees(Math.atan2(Math.abs(v[2]),horizontal));double[] face=rotate(cur,new double[]{0,0,1});
   double tilt=Math.toDegrees(Math.acos(Measure.clamp(Math.abs(face[2]),0,1)));approx=tilt>15;
   if(horizontal<.35||headingLost){headingLost=true;valid=false;return;}
   double cross=referenceVector[0]*v[1]-referenceVector[1]*v[0],dot=referenceVector[0]*v[0]+referenceVector[1]*v[1];
   double heading=Math.toDegrees(Math.atan2(cross,dot));value=unwrap(value,heading);valid=Double.isFinite(value);
  }
 }
 static double hingeCorrect(double raw,double offset){return Measure.clamp(raw-offset,0,360);}
 static boolean hingeValid(double raw,double max){return Double.isFinite(raw)&&raw>=0&&raw<=Math.min(360,max>0?max:360);}
}
