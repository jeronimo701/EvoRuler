package ru.jeronimo701.evoruler;
/** Preference never creates a sensor. Auto waits for real readings; On exposes a detected sensor. */
final class HingeMode {
 static final int AUTO=0,ON=1,OFF=2;
 static int normalize(int setting){return setting==ON||setting==OFF?setting:AUTO;}
 static boolean settings(boolean sensor){return sensor;}
 static boolean listens(boolean sensor,int setting){return sensor&&normalize(setting)!=OFF;}
 static boolean visible(boolean sensor,boolean observed,int setting){return listens(sensor,setting)&&(normalize(setting)==ON||observed);}
 static int instrument(int selected,boolean sensor,boolean observed,int setting){return selected==2&&!visible(sensor,observed,setting)?0:selected;}
 static int count(boolean sensor,boolean observed,int setting){return visible(sensor,observed,setting)?3:2;}
}
