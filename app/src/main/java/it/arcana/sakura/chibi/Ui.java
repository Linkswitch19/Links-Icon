package it.arcana.sakura.chibi;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

final class Ui {
  static final int BG=0xff17131f,CARD=0xff292233,ROSE=0xffffb6d1,INK=0xff38132b,TEXT=0xfffff5fa,MUTED=0xffcbbbd3;
  static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
  static GradientDrawable surface(Context c,int color,int r){
    GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,r));return d;
  }
  static RippleDrawable tap(Context c,int color,int r){
    return new RippleDrawable(ColorStateList.valueOf(color==ROSE?0x26000000:0x26ffffff),surface(c,color,r),null);
  }
  static void search(EditText e,String hint){
    e.setHint(hint);e.setSingleLine();e.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.search_symbol,0,0,0);
    e.setCompoundDrawablePadding(dp(e.getContext(),10));e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
  }
  static TextView label(Context c,String title,int size,int color){
    TextView t=new TextView(c);t.setText(title);t.setTextSize(size);t.setTextColor(color);
    t.setTypeface(Typeface.create("sans-serif-medium",0));t.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);return t;
  }
  static TextView menuItem(LinearLayout parent,int icon,String title,String detail,Runnable go){
    Context c=parent.getContext();int pad=dp(c,12);
    LinearLayout l=new LinearLayout(c);l.setGravity(Gravity.CENTER_VERTICAL);l.setPadding(pad,pad,pad,pad);
    l.setBackground(tap(c,0xff382e45,20));
    if(icon!=0){ImageView im=new ImageView(c);im.setImageResource(icon);l.addView(im,dp(c,42),dp(c,42));}
    LinearLayout lines=new LinearLayout(c);lines.setOrientation(1);lines.setPadding(icon==0?0:pad,0,pad,0);
    lines.addView(label(c,title,16,icon==0?0xffffa7ac:TEXT));
    TextView sub=null;if(!detail.isEmpty()){sub=label(c,detail,13,MUTED);sub.setTypeface(Typeface.DEFAULT);sub.setPadding(0,dp(c,3),0,0);lines.addView(sub);}
    l.addView(lines,new LinearLayout.LayoutParams(0,-2,1));l.addView(label(c,"›",24,MUTED));
    l.setMinimumHeight(dp(c,60));l.setOnClickListener(v->go.run());
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(c,10);parent.addView(l,lp);return sub;
  }
}
