package it.arcana.sakura.chibi;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public final class PackProgress extends Studio {
  Ring ring;
  ImageView icon;
  TextView name,percent,count;
  boolean manual(){return getIntent().getBooleanExtra("localBuild",false);}
  final class Ring extends View {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF track=new RectF();
    float fraction;
    Ring(){super(PackProgress.this);}
    protected void onSizeChanged(int w,int h,int ow,int oh){
      track.set(dp(11),dp(11),w-dp(11),h-dp(11));
    }
    protected void onDraw(Canvas c){
      float x=getWidth()/2f,y=getHeight()/2f;
      p.setStyle(Paint.Style.FILL);
      p.setShader(new RadialGradient(x,y,x,new int[]{0xff583654,0xff30213e,0x00271a30},null,Shader.TileMode.CLAMP));
      c.drawCircle(x,y,x,p);p.setShader(null);
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setStrokeWidth(dp(5));p.setColor(0xff44324f);c.drawOval(track,p);
      p.setShader(new LinearGradient(0,0,getWidth(),getHeight(),0xffb7a3ff,Ui.ROSE,Shader.TileMode.CLAMP));
      c.drawArc(track,-90,360*fraction,false,p);p.setShader(null);
    }
  }
  TextView line(LinearLayout parent,String text,int size,int color,int top){
    TextView t=Ui.label(this,text,size,color);t.setGravity(Gravity.CENTER);
    t.setPadding(0,dp(top),0,0);parent.addView(t,-1,-2);return t;
  }
  void showProgress(){
    ScrollView frame=new ScrollView(this);
    frame.setFitsSystemWindows(true);frame.setFillViewport(true);
    frame.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
      new int[]{0xff35213e,0xff191422,0xff181428}));
    LinearLayout center=new LinearLayout(this){
      protected void onMeasure(int w,int h){
        super.onMeasure(MeasureSpec.makeMeasureSpec(Math.min(MeasureSpec.getSize(w),dp(460)),MeasureSpec.EXACTLY),h);
      }
    };
    center.setOrientation(1);center.setGravity(Gravity.CENTER);
    center.setPadding(dp(20),dp(20),dp(20),dp(20));
    frame.addView(center,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_HORIZONTAL));
    TextView brand=line(center,"LINKS ICON",12,Ui.ROSE,0);brand.setLetterSpacing(.21f);
    info=line(center,getString(R.string.li_preparing_124),23,Ui.TEXT,10);
    info.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    FrameLayout hero=new FrameLayout(this);
    ring=new Ring();hero.addView(ring,-1,-1);
    icon=new ImageView(this);icon.setImageResource(R.drawable.arcana);
    icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
    hero.addView(icon,new FrameLayout.LayoutParams(dp(124),dp(124),Gravity.CENTER));
    LinearLayout.LayoutParams box=new LinearLayout.LayoutParams(dp(194),dp(194));
    box.setMargins(0,dp(22),0,dp(8));center.addView(hero,box);
    name=line(center,"Links Icon Pack",17,Ui.TEXT,6);
    name.setMaxLines(1);name.setEllipsize(android.text.TextUtils.TruncateAt.END);
    LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);
    card.setBackground(Ui.surface(this,0xff30253e,22));
    card.setPadding(dp(20),dp(16),dp(20),dp(16));
    LinearLayout.LayoutParams row=new LinearLayout.LayoutParams(-1,-2);
    row.setMargins(0,dp(24),0,dp(12));center.addView(card,row);
    count=Ui.label(this,getString(R.string.li_preparing_124),15,Ui.MUTED);
    card.addView(count,new LinearLayout.LayoutParams(0,-2,1));
    percent=Ui.label(this,"…",22,Ui.ROSE);card.addView(percent);
    TextView back=line(center,manual()?getString(R.string.li_return_studio):getString(R.string.li_back_to_gallery_262),14,Ui.ROSE,0);
    back.setMinHeight(dp(48));back.setOnClickListener(v->finish());
    setContentView(frame);
    if(installing>=0){ready();info.setText(R.string.li_waiting_for_android_confirmation_263);}
  }
  void preview(byte[] png,int done,int total,String label){
    BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=2;
    Bitmap thumb=BitmapFactory.decodeByteArray(png,0,png.length,opts);
    runOnUiThread(()->{
      if(isFinishing()||isDestroyed())return;
      ring.fraction=(float)done/total;ring.invalidate();
      icon.setImageBitmap(thumb);name.setText(label);
      count.setText(getString(R.string.li_icon_count,done,total));
      percent.setText((100*done/total)+"%");
      if(done==total)info.setText(R.string.li_signing);
    });
  }
  void ready(){
    ring.fraction=1;ring.invalidate();
    percent.setText("✓");count.setText(R.string.li_pack_ready_130);
    name.setText("Links Icon Pack");icon.setImageResource(R.drawable.arcana);
    info.setText(R.string.li_pack_ready_130);
  }
}
