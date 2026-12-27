package ru.jeronimo701.evoruler;
final class Measure {
 static double scale(double dpi){return Double.isFinite(dpi)&&dpi>=40&&dpi<=1500?dpi/25.4:160/25.4;}
 static double clamp(double x,double min,double max){return Math.max(min, Math.min(max,x));}
 static double arrowStep(int unit,int den){return unit==1?1:unit==2?2.54:unit==3?25.4/den:.1;}
 static String metric(double mm,boolean centimeters){
  long tenths=Math.max(0,Math.round(mm*10));
  if(!centimeters)return (tenths/10)+","+(tenths%10)+" мм";
  long wholeMm=Math.max(0,Math.round(mm));return (wholeMm/10)+","+(wholeMm%10)+" см";
 }
 static String[] readout(double mm,int unit,int lastMetric,int lastInches,int den,int mode){
  String metric=metric(mm,(unit<2?unit:lastMetric)==1);
  String inch=(unit>=2?unit:lastInches)==2?String.format(java.util.Locale.US,"%.3f″",mm/25.4).replace('.',','):"≈ "+fraction(mm,den);
  boolean primaryInches=mode==1||mode==2&&unit>=2;
  return new String[]{primaryInches?inch:metric,mode==2?(primaryInches?metric:inch):null};
 }
 static String fraction(double mm,int den){long n=Math.round(mm/25.4*den); long whole=n/den, rest=n%den;if(rest==0)return whole+"″";long d=den;while(rest%2==0&&d%2==0){rest/=2;d/=2;}return (whole==0?"":whole+" ")+rest+"/"+d+"″";}
 static float visual(float w,float marker,float offset,float half){return (float)clamp(marker+offset,half,w-half);}
 static float lerp(float a,float b,float t){return a+(b-a)*t;}
 static float[] handles(float w,float a,float b,float half,float gap){
  if(w<2*half)return new float[]{w/2,w/2};
  float lo=half,hi=w-half,sep=Math.min(hi-lo,2*half+gap);
  boolean order=a<=b;float x=(float)clamp(order?a:b,lo,hi),y=(float)clamp(order?b:a,lo,hi);
  if(y-x<sep){float center=(x+y)/2;x=center-sep/2;y=center+sep/2;if(x<lo){x=lo;y=lo+sep;}if(y>hi){y=hi;x=hi-sep;}}
  return order?new float[]{x,y}:new float[]{y,x};
 }
 static float[] place(float w,float l,float r,float measured,float padding){
  float span=r-l, before=l, after=w-r;float x,space;
  if(span>=measured+2*padding){x=(l+r)/2;space=span;}
  else if(before>=after){x=before/2;space=before;}else{x=(r+w)/2;space=after;}
  if(space<measured+2*padding&&span>space){x=(l+r)/2;space=span;}
  if(space<=2*padding){x=w/2;space=w;}
  float factor=Math.min(1,Math.max(.1f,(space-2*padding)/Math.max(1,measured)));
  return new float[]{x,factor};
 }
 static double angle(double a,double b){return Math.toDegrees(Math.atan2(a,b));}
 static double delta(double a,double b){return (a-b+540)%360-180;}
 static double plane(double[] a,double[] b){double dot=0,aa=0,bb=0;for(int i=0;i<3;i++){dot+=a[i]*b[i];aa+=a[i]*a[i];bb+=b[i]*b[i];}return aa*bb==0?Double.NaN:Math.toDegrees(Math.acos(clamp(dot/Math.sqrt(aa*bb),-1,1)));}
}
