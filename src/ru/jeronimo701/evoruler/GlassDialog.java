package ru.jeronimo701.evoruler;
import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

// App-owned glass dialog with native accessibility, keyboard input, focus and scrolling.
final class GlassDialog {
 final Activity context;final boolean carbon;final int amber=0xffffbf43,white=0xfff4f4f4,muted=0xffbdbfc3;
 String title="",message="",positive,negative;View content;String[] items,groupNames;String[][] groupItems;int[][] groupIds;boolean[] groupOpen;int chosen=-1;boolean single=false,lowerHalf=false;
 DialogInterface.OnClickListener choice,yes,no;
 GlassDialog(Activity c,boolean dark){context=c;carbon=dark;}
 GlassDialog setLowerHalf(boolean lower){lowerHalf=lower;return this;}
 GlassDialog setTitle(String t){title=t;return this;}
 GlassDialog setMessage(String t){message=t;return this;}
 GlassDialog setItems(String[] s,DialogInterface.OnClickListener f){items=s;choice=f;single=false;return this;}
 GlassDialog setSingleChoiceItems(String[] s,int i,DialogInterface.OnClickListener f){items=s;chosen=i;choice=f;single=true;return this;}
 GlassDialog setView(View v){content=v;return this;}
 GlassDialog setGroups(String[] names,String[][] rows,int[][] ids,boolean[] open,DialogInterface.OnClickListener listener){groupNames=names;groupItems=rows;groupIds=ids;groupOpen=open;choice=listener;return this;}
 GlassDialog setPositiveButton(String t,DialogInterface.OnClickListener f){positive=t;yes=f;return this;}
 GlassDialog setNegativeButton(String t,DialogInterface.OnClickListener f){negative=t;no=f;return this;}
 int dp(float v){return Math.round(v*context.getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color,int stroke,float radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
 Drawable pill(boolean selected){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{selected?0xff4b4030:0xff3c3e42,selected?0xff3c3325:0xff2d2f33});d.setCornerRadius(dp(20));d.setStroke(dp(selected?1.5f:1),selected?amber:0xff73767c);return new RippleDrawable(ColorStateList.valueOf(0x30ffbf43),d,null);}
 TextView text(String s,float sp,int col,boolean bold){TextView v=new TextView(context);v.setText(s);v.setTextColor(col);v.setTextSize(sp);v.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return v;}
 TextView button(String s,boolean selected){TextView v=text(s,15,selected?amber:white,true);v.setGravity(Gravity.CENTER);v.setMinHeight(dp(48));v.setPadding(dp(14),dp(8),dp(14),dp(8));v.setBackground(pill(selected));v.setFocusable(true);v.setClickable(true);v.setSelected(selected);return v;}
 LinearLayout.LayoutParams rowParams(){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(7);return lp;}
 Dialog show(){
  int style=context.getResources().getIdentifier("EvoGlassDialog","style",context.getPackageName());Dialog d=style==0?new Dialog(context):new Dialog(context,style);d.requestWindowFeature(Window.FEATURE_NO_TITLE);d.setCanceledOnTouchOutside(true);
  LinearLayout root=new LinearLayout(context);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(12),dp(16),dp(12));root.setBackground(bg(carbon?0xf51b1c1e:0xf524262a,0xff777a80,22));
  if(!title.isEmpty()){TextView heading=text(title,20,white,true);heading.setGravity(Gravity.CENTER);heading.setPadding(0,dp(3),0,dp(9));root.addView(heading,new LinearLayout.LayoutParams(-1,-2));}
  ScrollView scroll=new ScrollView(context){@Override protected void onMeasure(int w,int h){int height=context.getResources().getDisplayMetrics().heightPixels;if(lowerHalf)height=Math.round(height*.46f)-dp(8);super.onMeasure(w,MeasureSpec.makeMeasureSpec(Math.min(MeasureSpec.getSize(h)>0?MeasureSpec.getSize(h):height,Math.max(dp(lowerHalf?20:90),height-dp(135))),MeasureSpec.AT_MOST));}};
  scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);LinearLayout list=new LinearLayout(context);list.setOrientation(LinearLayout.VERTICAL);
  if(!message.isEmpty()){TextView body=text(message,15,white,false);body.setPadding(dp(4),dp(3),dp(4),dp(8));list.addView(body,rowParams());}
  if(content!=null){if(content instanceof EditText){EditText edit=(EditText)content;edit.setTextColor(white);edit.setHintTextColor(muted);edit.setHighlightColor(0x55ffbf43);edit.setTextSize(18);edit.setPadding(dp(14),dp(10),dp(14),dp(10));edit.setBackground(bg(0xff303236,amber,16));edit.setBackgroundTintList(null);edit.setSelectAllOnFocus(true);if(android.os.Build.VERSION.SDK_INT>=29){GradientDrawable cursor=bg(amber,0,1);cursor.setSize(dp(2),dp(22));edit.setTextCursorDrawable(cursor);}}list.addView(content,rowParams());}
  if(items!=null)for(int i=0;i<items.length;i++){final int at=i;TextView b=button(items[i],single&&chosen==i);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);if(single)b.setContentDescription(items[i]+(chosen==i?", выбрано":""));b.setOnClickListener(v->{if(!single)d.dismiss();if(choice!=null)choice.onClick(d,at);});list.addView(b,rowParams());}
  if(groupNames!=null)for(int i=0;i<groupNames.length;i++){final int gi=i;TextView header=button(groupNames[i]+(groupOpen[i]?"   ▴":"   ▾"),groupOpen[i]);header.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);header.setContentDescription(groupNames[i]+(groupOpen[i]?", раскрыто":", свернуто"));list.addView(header,rowParams());
   LinearLayout children=new LinearLayout(context);children.setOrientation(LinearLayout.VERTICAL);children.setPadding(dp(12),0,0,0);children.setVisibility(groupOpen[i]?View.VISIBLE:View.GONE);list.addView(children,new LinearLayout.LayoutParams(-1,-2));
   for(int j=0;j<groupItems[i].length;j++){final int id=groupIds[i][j];TextView item=button(groupItems[i][j],false);item.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);children.addView(item,rowParams());item.setOnClickListener(v->{d.dismiss();if(choice!=null)choice.onClick(d,id);});}
   header.setOnClickListener(v->{groupOpen[gi]=!groupOpen[gi];android.transition.AutoTransition transition=new android.transition.AutoTransition();transition.setDuration(150);android.transition.TransitionManager.beginDelayedTransition(list,transition);children.setVisibility(groupOpen[gi]?View.VISIBLE:View.GONE);header.setText(groupNames[gi]+(groupOpen[gi]?"   ▴":"   ▾"));header.setTextColor(groupOpen[gi]?amber:white);header.setBackground(pill(groupOpen[gi]));header.setContentDescription(groupNames[gi]+(groupOpen[gi]?", раскрыто":", свернуто"));});
  }
  scroll.addView(list,new ScrollView.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,-2));
  if(positive!=null||negative!=null){LinearLayout actions=new LinearLayout(context);actions.setOrientation(LinearLayout.HORIZONTAL);actions.setGravity(Gravity.CENTER);LinearLayout.LayoutParams actionRow=rowParams();actionRow.topMargin=dp(10);root.addView(actions,actionRow);
   if(negative!=null){TextView b=button(negative,false);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.rightMargin=positive!=null?dp(8):0;actions.addView(b,lp);b.setOnClickListener(v->{d.dismiss();if(no!=null)no.onClick(d,DialogInterface.BUTTON_NEGATIVE);});}
   if(positive!=null){TextView b=button(positive,true);actions.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{d.dismiss();if(yes!=null)yes.onClick(d,DialogInterface.BUTTON_POSITIVE);});}
  }
  Window window=d.getWindow();window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setDimAmount(.68f);window.setWindowAnimations(android.R.style.Animation_Dialog);d.setContentView(root);
  d.show();int width=context.getResources().getDisplayMetrics().widthPixels;window.setLayout(Math.min(width-dp(24),dp(540)),-2);if(lowerHalf){window.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);WindowManager.LayoutParams lp=window.getAttributes();lp.y=dp(8);window.setAttributes(lp);}else window.setGravity(Gravity.CENTER);
  root.setAlpha(0f);root.setScaleX(.97f);root.setScaleY(.97f);root.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(160).start();
  return d;
 }
}
