package it.arcana.sakura.chibi;
import android.view.Gravity;
import android.widget.*;
public final class PackProgress extends Studio {
  void showProgress(){
    ScrollView frame=new ScrollView(this);
    frame.setFitsSystemWindows(true);
    frame.setFillViewport(true);
    frame.setBackgroundColor(Ui.BG);
    LinearLayout center=new LinearLayout(this);
    center.setOrientation(LinearLayout.VERTICAL);
    center.setGravity(Gravity.CENTER);
    center.setPadding(dp(24),dp(24),dp(24),dp(24));
    frame.addView(center);
    ImageView emblem=new ImageView(this);
    emblem.setImageResource(R.drawable.arcana);
    center.addView(emblem,dp(94),dp(94));
    TextView title=Ui.label(this,"Links Icon",26,Ui.TEXT);
    title.setPadding(0,dp(14),0,dp(18));
    center.addView(title);
    ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
    bar.setIndeterminate(true);
    bar.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(Ui.ROSE));
    center.addView(bar,dp(218),dp(12));
    info=Ui.label(this,getString(R.string.li_updating_icons_76),16,Ui.MUTED);
    info.setGravity(Gravity.CENTER);
    info.setPadding(0,dp(12),0,dp(24));
    center.addView(info);
    TextView back=Ui.label(this,getString(R.string.li_back_to_gallery_262),15,Ui.ROSE);
    back.setBackground(Ui.tap(this,Ui.CARD,18));
    back.setGravity(Gravity.CENTER);
    back.setOnClickListener(v->finish());
    center.addView(back,dp(210),dp(50));
    setContentView(frame);
  }
}
