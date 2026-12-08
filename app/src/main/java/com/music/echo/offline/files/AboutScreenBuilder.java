package com.music.echo.offline.files;

import com.music.echo.offline.R;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Compact, single-viewport creator profile for ToxiFiles. */
final class AboutScreenBuilder {
    private static final String BIO = "A practical problem-solver with a creative mindset. Passionate about technology, coding, gaming and continuous learning.";
    private static final String[] SKILLS = {"Java", "Python", "SQL", "JavaScript", "Android", "C/C++"};
    private final Activity activity;
    private final LinearLayout about;
    private final Runnable onBack;

    private AboutScreenBuilder(Activity activity, LinearLayout about, Runnable onBack) {
        if (activity == null || about == null || onBack == null) throw new IllegalArgumentException("About screen dependencies are required");
        this.activity = activity; this.about = about; this.onBack = onBack;
    }
    static void populate(Activity activity, LinearLayout about, Runnable onBack, String fallbackVersionName) {
        new AboutScreenBuilder(activity, about, onBack).build();
    }
    private static final float CONTENT_SCALE = 1.16f;
    private int dp(float value) { return ToxiVisualSystem.dp(ToxiThemeEngine.spacing(value * CONTENT_SCALE)); }
    private LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(t), dp(r), dp(b)); return p;
    }
    private void build() {
        about.removeAllViews(); about.setOrientation(LinearLayout.VERTICAL); about.setGravity(Gravity.TOP);
        about.setPadding(dp(14), dp(4), dp(14), dp(8)); about.setClipToPadding(false);
        header(); profile(); bio(); skills(); product(); contacts(); footer();
    }
    private void header() {
        LinearLayout row = new LinearLayout(activity); row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView back = ToxiVisualSystem.iconButton(activity, ToxiIcons.BACK, ToxiVisualSystem.TEXT_PRIMARY);
        back.setContentDescription("Back"); back.setOnClickListener(v -> onBack.run());
        row.addView(back, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout labels = new LinearLayout(activity); labels.setOrientation(LinearLayout.VERTICAL); labels.setPadding(dp(10),0,0,0);
        TextView title = txt("ABOUT",15,ToxiVisualSystem.TEXT_PRIMARY,true); title.setLetterSpacing(.12f); labels.addView(title);
        TextView sub = txt("CREATOR PROFILE",9,ToxiVisualSystem.TEXT_SECONDARY,true); sub.setLetterSpacing(.16f); sub.setPadding(0,dp(2),0,0); labels.addView(sub);
        row.addView(labels,new LinearLayout.LayoutParams(0,-2,1f)); about.addView(row,lp(-1,dp(44),0,0,0,8));
    }
    private void profile() {
        LinearLayout card = glass(22); card.setOrientation(LinearLayout.HORIZONTAL); card.setGravity(Gravity.CENTER_VERTICAL); card.setPadding(dp(12),dp(12),dp(12),dp(12));
        ImageView avatar = new ImageView(activity); avatar.setImageResource(R.drawable.chandu_profile); avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
        avatar.setBackground(rounded(16,true)); avatar.setClipToOutline(true); avatar.setContentDescription("CHANDU profile photo");
        card.addView(avatar,new LinearLayout.LayoutParams(dp(88),dp(88)));
        LinearLayout copy = new LinearLayout(activity); copy.setOrientation(LinearLayout.VERTICAL); copy.setGravity(Gravity.CENTER_VERTICAL); copy.setPadding(dp(14),0,0,0);
        TextView name=txt("CHANDU",25,ToxiVisualSystem.TEXT_PRIMARY,true); name.setLetterSpacing(.08f); copy.addView(name);
        TextView role=txt("Corporate Professional · Developer · Gamer",10.5f,ToxiVisualSystem.TEXT_SECONDARY,true); role.setMaxLines(2); role.setPadding(0,dp(4),0,0); copy.addView(role);
        TextView line=txt("Building ideas into experiences that matter.",11.5f,ToxiVisualSystem.TEXT_PRIMARY,false);
        line.setTypeface(Typeface.create(ToxiVisualSystem.fontFamily(),Typeface.ITALIC)); line.setMaxLines(2); line.setPadding(0,dp(7),0,0); copy.addView(line);
        card.addView(copy,new LinearLayout.LayoutParams(0,-2,1f)); about.addView(card,lp(-1,-2,0,0,0,9));
    }
    private void bio() {
        LinearLayout card=glass(18); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(13),dp(10),dp(13),dp(11));
        eyebrow(card,"ABOUT ME"); TextView body=txt(BIO,11.2f,ToxiVisualSystem.TEXT_PRIMARY,false); body.setLineSpacing(dp(2),1.02f); body.setPadding(0,dp(5),0,0); card.addView(body);
        about.addView(card,lp(-1,-2,0,0,0,8));
    }
    private void skills() {
        LinearLayout section=new LinearLayout(activity); section.setOrientation(LinearLayout.VERTICAL); eyebrow(section,"SKILLS");
        for(int r=0;r<2;r++){ LinearLayout row=new LinearLayout(activity); row.setGravity(Gravity.CENTER_VERTICAL);
            for(int c=0;c<3;c++){ int index=r*3+c; LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(31),1f); if(c>0)p.leftMargin=dp(5); row.addView(skill(SKILLS[index]),p); }
            section.addView(row,lp(-1,dp(31),0,r==0?6:5,0,0)); }
        about.addView(section,lp(-1,-2,0,0,0,9));
    }
    private View skill(String value) { TextView v=txt(value,10.5f,ToxiVisualSystem.TEXT_PRIMARY,true); v.setGravity(Gravity.CENTER); v.setSingleLine(true); v.setEllipsize(android.text.TextUtils.TruncateAt.END); v.setBackground(rounded(12,false)); return v; }
    private void product() {
        LinearLayout card=glass(18); card.setGravity(Gravity.CENTER_VERTICAL); card.setPadding(dp(13),dp(9),dp(13),dp(9));
        ImageView icon=new ImageView(activity); icon.setImageDrawable(ToxiIcons.symbol(ToxiIcons.FOLDER,ToxiVisualSystem.ACCENT)); icon.setPadding(dp(9),dp(9),dp(9),dp(9)); icon.setBackground(rounded(13,true)); card.addView(icon,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout copy=new LinearLayout(activity); copy.setOrientation(LinearLayout.VERTICAL); copy.setPadding(dp(11),0,0,0); copy.addView(txt("ToxiFiles",14,ToxiVisualSystem.TEXT_PRIMARY,true));
        TextView detail=txt("Liquid Glass Android File Manager",10.5f,ToxiVisualSystem.TEXT_SECONDARY,false); detail.setPadding(0,dp(3),0,0); copy.addView(detail);
        card.addView(copy,new LinearLayout.LayoutParams(0,-2,1f)); about.addView(card,lp(-1,-2,0,0,0,8));
    }
    private void contacts() {
        LinearLayout section=new LinearLayout(activity); section.setOrientation(LinearLayout.VERTICAL); eyebrow(section,"CONNECT");
        socialRow(section,contact("GH","GitHub","testingper86-commits","https://github.com/testingper86-commits"),contact("IG","Instagram","@_chandu_rp_1","https://www.instagram.com/_chandu_rp_1/"));
        socialRow(section,contact("FB","Facebook","chand.p.319","https://www.facebook.com/chand.p.319/"),contact("TG","Telegram","Toxiiii2k23","https://t.me/Toxiiii2k23"));
        about.addView(section,lp(-1,-2,0,0,0,5));
    }
    private void socialRow(LinearLayout parent,View first,View second) {
        LinearLayout row=new LinearLayout(activity); row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,dp(42),1f); a.rightMargin=dp(4);
        LinearLayout.LayoutParams b=new LinearLayout.LayoutParams(0,dp(42),1f); b.leftMargin=dp(4);
        row.addView(first,a); row.addView(second,b); parent.addView(row,lp(-1,dp(42),0,dp(6),0,0));
    }
    private View contact(String monogram,String label,String handle,String url) {
        LinearLayout card=glass(14); card.setGravity(Gravity.CENTER_VERTICAL); card.setPadding(dp(8),dp(5),dp(7),dp(5));
        TextView mark=txt(monogram,9.5f,ToxiVisualSystem.signalTextColor(),true); mark.setGravity(Gravity.CENTER); mark.setBackground(rounded(9,true)); card.addView(mark,new LinearLayout.LayoutParams(dp(28),dp(28)));
        LinearLayout copy=new LinearLayout(activity); copy.setOrientation(LinearLayout.VERTICAL); copy.setPadding(dp(7),0,0,0); copy.addView(txt(label,10.5f,ToxiVisualSystem.TEXT_PRIMARY,true));
        TextView value=txt(handle,8.5f,ToxiVisualSystem.TEXT_SECONDARY,false); value.setSingleLine(true); value.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE); copy.addView(value);
        card.addView(copy,new LinearLayout.LayoutParams(0,-2,1f)); card.setClickable(true); card.setFocusable(true); card.setContentDescription("Open "+label+" profile "+handle);
        card.setOnClickListener(v->{ToxiVisualSystem.feedback(v);open(url);}); ToxiVisualSystem.interactive(card); return card;
    }
    private void footer() {
        LinearLayout row=new LinearLayout(activity); row.setOrientation(LinearLayout.VERTICAL); row.setGravity(Gravity.CENTER);
        TextView email=txt("CONTACT  ·  testingper86@gmail.com",9.5f,ToxiVisualSystem.TEXT_SECONDARY,true); email.setGravity(Gravity.CENTER); email.setSingleLine(true); email.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE); email.setClickable(true); email.setFocusable(true); email.setOnClickListener(v->open("mailto:testingper86@gmail.com")); row.addView(email);
        TextView copy=txt("© 2026 CHANDU  ·  TOXIFILES",9,ToxiVisualSystem.TEXT_SECONDARY,true); copy.setLetterSpacing(.08f); copy.setGravity(Gravity.CENTER); copy.setPadding(0,dp(5),0,0); row.addView(copy);
        about.addView(row,lp(-1,-2,0,2,0,0));
    }
    private void eyebrow(LinearLayout parent,String label) { TextView v=txt(label,9.5f,ToxiVisualSystem.signalTextColor(),true); v.setLetterSpacing(.15f); parent.addView(v,new LinearLayout.LayoutParams(-1,-2)); }
    private LinearLayout glass(int radius) { LinearLayout v=new LinearLayout(activity); v.setBackground(ToxiVisualSystem.surface(radius,true)); v.setElevation(0f); return v; }
    private GradientDrawable rounded(int radius,boolean accent) {
        int tint=accent?Color.argb(ToxiVisualSystem.LIGHT_MODE?24:54,Color.red(ToxiVisualSystem.ACCENT),Color.green(ToxiVisualSystem.ACCENT),Color.blue(ToxiVisualSystem.ACCENT)):Color.argb(ToxiVisualSystem.LIGHT_MODE?18:38,255,255,255);
        GradientDrawable d=new GradientDrawable(); d.setColor(tint); d.setCornerRadius(dp(radius)); d.setStroke(dp(1),ToxiVisualSystem.EDGE_STROKE); return d;
    }
    private TextView txt(String value,float size,int color,boolean bold) { TextView v=ToxiVisualSystem.text(activity,value,size * 1.10f,color,bold); v.setIncludeFontPadding(false); return v; }
    private void open(String destination) {
        Uri uri=Uri.parse(destination); String scheme=uri.getScheme();
        boolean web="https".equalsIgnoreCase(scheme)&&uri.getHost()!=null;
        boolean email="mailto".equalsIgnoreCase(scheme)&&uri.getSchemeSpecificPart()!=null;
        if(!web&&!email){ToxiVisualSystem.toast(activity,"Invalid contact link");return;}
        try{activity.startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(Exception e){ToxiVisualSystem.toast(activity,"Could not open link");}
    }
}
