package ru.jeronimo701.evoruler;

/** Gravity-only inclinometer; no claim to measure yaw about gravity. */
final class LevelMath {
 static final int FLAT=0,HORIZONTAL=1,VERTICAL=2;
 static final double TOLERANCE=.35;
 static String liveLabel(double angle,boolean valid,boolean steady){if(!valid||!Double.isFinite(angle))return "–";return (steady?"":"≈ ")+String.format(java.util.Locale.US,"%+.1f°",Math.abs(angle)<.05?0:angle).replace('.',',');}
 static double norm(double[] a){return Math.sqrt(a[0]*a[0]+a[1]*a[1]+a[2]*a[2]);}
 static double[] unit(double[] a){double n=norm(a);return Double.isFinite(n)&&n>1e-9?new double[]{a[0]/n,a[1]/n,a[2]/n}:null;}
 static double dot(double[] a,double[] b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];}
 static double[] cross(double[] a,double[] b){return new double[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};}
 static double angle(double[] a,double[] b){double[] x=unit(a),y=unit(b);return x==null||y==null?Double.NaN:Math.toDegrees(Math.atan2(norm(cross(x,y)),Measure.clamp(dot(x,y),-1,1)));}
 // Android sensor axes are natural-display axes; remap to the actual current display.
 static double[] oriented(double[] a,int rotation){switch(rotation){case 1:return new double[]{-a[1],a[0],a[2]};case 2:return new double[]{-a[0],-a[1],a[2]};case 3:return new double[]{a[1],-a[0],a[2]};default:return a.clone();}}
 static int axis(int mode){return mode==FLAT?2:mode==HORIZONTAL?1:0;}
 static int side(int mode,double[] g){return g[axis(mode)]<0?-1:1;}
 static double[] ideal(int mode,int side){double[] i={0,0,0};i[axis(mode)]=side<0?-1:1;return i;}
 static boolean compatible(int mode,double[] g){double[] v=unit(g);return v!=null&&Math.abs(v[axis(mode)])>=.50;}
 static int candidate(double[] g){double[] v=unit(g);if(v==null)return -1;double x=Math.abs(v[0]),y=Math.abs(v[1]),z=Math.abs(v[2]);if(z>=.70&&z>=Math.max(x,y)+.08)return FLAT;if(y>=.70&&y>=Math.max(x,z)+.08)return HORIZONTAL;if(x>=.70&&x>=Math.max(y,z)+.08)return VERTICAL;return -1;}
 static final class Auto {
  int current=FLAT,pending=-1;long pendingSince;
  void reset(){pending=-1;}
  int update(double[] g,long now,boolean stable){int c=stable?candidate(g):-1;
   if(c<0||c==current){pending=-1;return current;}
   if(c!=pending){pending=c;pendingSince=now;}
   else if(now-pendingSince>=140){current=c;pending=-1;}
   return current;
  }
 }
 // Minimal rigid rotation ref -> ideal. This removes a physical zero tilt without subtracting unrelated Euler angles.
 static double[] corrected(int mode,double[] g,double[] reference){
  double[] q=unit(g);if(q==null)return null;
  double[] ref=reference==null?ideal(mode,side(mode,g)):unit(reference);if(ref==null)return q;
  double[] target=ideal(mode,side(mode,ref)),v=cross(ref,target);double c=dot(ref,target);
  // The reference is captured only in a compatible posture, hence no antipodal singularity.
  if(c<-0.999999)return q;
  double[] vq=cross(v,q),vvq=cross(v,vq);
  return new double[]{q[0]+vq[0]+vvq[0]/(1+c),q[1]+vq[1]+vvq[1]/(1+c),q[2]+vq[2]+vvq[2]/(1+c)};
 }
 static double tilt(double[] g,int axis){if(g==null)return Double.NaN;return Math.toDegrees(Math.atan2(g[axis],Math.hypot(g[(axis+1)%3],g[(axis+2)%3])));}
 static final class Reading{
  final double x,y,primary,change;final boolean centered;
  Reading(double x,double y,double p,double ch,boolean centered){this.x=x;this.y=y;primary=p;change=ch;this.centered=centered;}
 }
 static Reading reading(int mode,double[] g,double[] ref){
  double[] q=corrected(mode,g,ref);double x=tilt(q,0),y=tilt(q,1);
  double primary=mode==VERTICAL?y:x;
  double change=ref==null?angle(g,ideal(mode,side(mode,g))):angle(g,ref);
  // Relative upside-down is not mistaken for exact zero despite the two component inclinations.
  boolean sameSide=q!=null&&q[axis(mode)]*side(mode,ref==null?g:ref)>0;
  boolean centered=sameSide&&(mode==FLAT?Math.hypot(x,y)<=TOLERANCE:Math.abs(primary)<=TOLERANCE);
  return new Reading(x,y,primary,change,centered);
 }
 static final class Motion {
  double[] raw,filtered;long last,quietSince;boolean quiet=false;
  void reset(){raw=filtered=null;last=quietSince=0;quiet=false;}
  boolean sample(double[] a,long now){
   double n=norm(a);if(!Double.isFinite(n)||n<7||n>13){quiet=false;quietSince=now;return false;}
   if(raw==null){raw=a.clone();filtered=a.clone();last=quietSince=now;quiet=false;return true;}
   long elapsed=Math.max(1,now-last);double speed=angle(raw,a)*1000/elapsed;
   if(elapsed>750||Math.abs(n-9.81)>1.0||speed>22){quietSince=now;quiet=false;}
   else quiet=now-quietSince>=300;
   double k=1-Math.exp(-elapsed/110.0);for(int j=0;j<3;j++)filtered[j]+=k*(a[j]-filtered[j]);raw=a.clone();last=now;return true;
  }
  void movement(long now){quietSince=now;quiet=false;}
 }
 static final class Geometry{
  final float cx,cy,radius,readX,readY,vialHalf,vialThin;
  Geometry(float x,float y,float r,float tx,float ty,float a,float b){cx=x;cy=y;radius=r;readX=tx;readY=ty;vialHalf=a;vialThin=b;}
 }
 static Geometry geometry(int mode,float w,float h,float u){
  // A horizontal workspace on both folded and unfolded displays.
  float top=70*u,bottom=h-95*u,cy=(top+bottom)/2;
  if(mode==HORIZONTAL){float half=Math.min(w*.35f,260*u);return new Geometry(w/2,Math.min(cy-35*u,h*.42f),0,w/2,h*.68f,half,32*u);}
  float cx=w*.32f,readX=w*.69f,r=Math.min(Math.min(w*.22f,(bottom-top)*.45f),115*u);float half=Math.min((bottom-top)*.45f,120*u);
  return new Geometry(cx,cy,r,readX,cy,half,30*u);
 }
 static String key(String profile,int rotation,int mode,int side){return "level5:"+profile+":"+rotation+":"+mode+":"+side;}
}
