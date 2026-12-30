package com.ratagym.app;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import static com.ratagym.app.Engine.*;

@SuppressWarnings("deprecation")
abstract class GymUI extends Activity {
    static final int BG=0xff0d0d0d, CARD=0xff1b1b1b, TILE=0xff2b2b2b, LINE=0xff303030,
            TEXT=0xfffafafa, DIM=0xffadadad, ACCENT=0xffffffff, INK=0xff0e0e0e, RED=0xffff9086;
    static final int F=-1, W=-2;
    static final Locale ES=new Locale("es","AR");
    Engine gym;
    LinearLayout root, body;
    ScrollView scroll;
    Runnable back;
    AnimatedImageDrawable playing;
    final android.util.LruCache<String,Bitmap> thumbs=new android.util.LruCache<>(60);

    int dp(int n) { return n<=0?n:Math.round(n*getResources().getDisplayMetrics().density); }
    LinearLayout box(boolean row) {
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(row?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if(row) l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    void pad(View v,int h,int y) { v.setPadding(dp(h),dp(y),dp(h),dp(y)); }
    <T extends View> T add(LinearLayout l,T v,int w,int h,float weight) {
        l.addView(v,new LinearLayout.LayoutParams(dp(w),dp(h),weight)); return v;
    }
    <T extends View> T add(LinearLayout l,T v,int w,int h) {return add(l,v,w,h,0);}
    LinearLayout row(LinearLayout l) {return add(l,box(true),F,W);}
    LinearLayout col(LinearLayout l) {return add(l,box(false),F,W);}
    LinearLayout flex(LinearLayout l) {return add(l,box(false),0,W,1);}
    void space(LinearLayout l,int d) {add(l,new Space(this),d,d);}
    void line(LinearLayout l) {add(l,new View(this),F,1).setBackgroundColor(LINE);}
    GradientDrawable bg(int color,int r) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(r)); return d;
    }
    void click(View v,Runnable r) {
        v.setForeground(new RippleDrawable(ColorStateList.valueOf(0x38aaaaaa),null,bg(Color.WHITE,14)));
        v.setOnClickListener(a->r.run());
    }
    TextView text(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this);
        t.setIncludeFontPadding(false);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }
    TextView title(LinearLayout l,String s,int size) {return add(l,text(s,size,TEXT,true),F,W);}
    TextView note(LinearLayout l,String s) {
        TextView t=add(l,text(s,14,DIM,false),F,W); t.setLineSpacing(dp(2),1); return t;
    }
    TextView label(LinearLayout l,String s) {
        TextView t=add(l,text(s.toUpperCase(ES),11,DIM,true),F,W);
        t.setLetterSpacing(.11f); return t;
    }
    void single(TextView t) {t.setMaxLines(1);t.setEllipsize(TextUtils.TruncateAt.END);}
    int drawable(String s) {return getResources().getIdentifier(s,"drawable",getPackageName());}
    ImageView icon(String name,int tint) {
        ImageView i=new ImageView(this);i.setImageResource(drawable("ic_"+name));i.setColorFilter(tint); return i;
    }
    ImageView action(LinearLayout l,String name,String desc,Runnable r) {
        ImageView i=add(l,icon(name,TEXT),44,44);pad(i,11,11);i.setContentDescription(desc);click(i,r);return i;
    }
    TextView btn(String s,boolean primary,Runnable r) {
        TextView t=text(s,15,primary?INK:TEXT,true);t.setGravity(Gravity.CENTER);
        t.setBackground(bg(primary?ACCENT:TILE,15));pad(t,12,10);t.setMinHeight(dp(50)); click(t,r);return t;
    }
    TextView link(LinearLayout l,String s,Runnable r) {
        TextView t=add(l,text(s,14,ACCENT,true),W,44);pad(t,7,0);click(t,r);return t;
    }
    LinearLayout card(LinearLayout l) {
        LinearLayout p=col(l); p.setBackground(bg(CARD,19));pad(p,15,15);return p;
    }
    EditText input(String hint,String value,int type) {
        EditText t=new EditText(this); t.setSingleLine(true); t.setInputType(type);
        t.setHint(hint);t.setText(value);t.setTextColor(TEXT);t.setHintTextColor(DIM);t.setTextSize(16);
        t.setBackground(bg(TILE,13));pad(t,13,9);t.setMinHeight(dp(50));t.setSelectAllOnFocus(true);
        return t;
    }
    void watch(EditText t,Runnable r) {
        t.addTextChangedListener(new TextWatcher(){
            public void onTextChanged(CharSequence s,int start,int before,int count){r.run();}
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void afterTextChanged(Editable e){}
        });
    }
    void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    void confirm(String question,String yes,Runnable r) {
        new AlertDialog.Builder(this).setTitle(question).setNegativeButton("Cancelar",null)
            .setPositiveButton(yes,(d,n)->r.run()).show();
    }
    void page(Runnable prev) {
        if(playing!=null) {playing.stop();playing=null;}
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);
        back=prev;root.removeAllViews();root.setBackgroundColor(BG);
        scroll=add(root,new ScrollView(this),F,0,1);
        scroll.setVerticalScrollBarEnabled(false);scroll.setFillViewport(true);
        body=box(false);body.setPadding(dp(18),dp(14),dp(18),dp(22));scroll.addView(body);
    }
    LinearLayout header(String s) {
        LinearLayout h=row(body);
        if(back!=null) action(h,"back","Volver",back);
        TextView t=add(h,text(s,back==null?28:21,TEXT,true),0,48,1);single(t);
        return h;
    }
    LinearLayout footer() {
        LinearLayout f=row(root);pad(f,18,10);f.setBackgroundColor(BG);return f;
    }
    @Override public void onBackPressed() {if(back!=null)back.run();else super.onBackPressed();}
    static String kg(long v) {return BigDecimal.valueOf(v,2).stripTrailingZeros().toPlainString().replace('.',',');}
    static String time(long s) {return String.format(Locale.ROOT,"%02d:%02d",s/60,s%60);}
    static String date(long epoch,String fmt) {return new SimpleDateFormat(fmt,ES).format(new Date(epoch*1000));}
    static String rest(int s) {return s==0?"Sin descanso":time(s)+" min";}
    static String goalText(JSONObject g) {
        if(g.has("minutes"))return g.optInt("minutes")+" min";
        String mass=g.has("kg100")?kg(g.optInt("kg100"))+" kg   ·   ":"";
        return mass+g.optInt("sets")+" × "+g.optInt("reps")+"   ·   "+rest(g.optInt("rest"));
    }
    String name(String id) {return gym.catalog.get(id).optString("name");}
    Bitmap bitmap(String path) {
        if(path.isEmpty()) return null;
        Bitmap b=thumbs.get(path);
        if(b==null) try(InputStream s=getAssets().open(path)){
            b=BitmapFactory.decodeStream(s);if(b!=null) thumbs.put(path,b);
        } catch(IOException ignored){}
        return b;
    }
    ImageView thumb(LinearLayout l,String id,int size) {
        ImageView i=add(l,new ImageView(this),size,size);
        i.setBackground(bg(TILE,13));pad(i,3,3);
        setThumb(i,id);return i;
    }
    void setThumb(ImageView i,String id) {
        if(Engine.STAIRS.equals(id)){i.setImageResource(drawable("ic_stairs"));return;}
        Bitmap b=bitmap(gym.catalog.get(id).optString("thumb"));
        if(b!=null) i.setImageBitmap(b);else i.setImageResource(drawable("ic_gym"));
    }
    void demo(LinearLayout l,String id,int height) {
        JSONObject x=gym.catalog.get(id);
        ImageView image=add(l,new ImageView(this),F,height);
        image.setContentDescription(name(id));image.setBackground(bg(0xff262626,20));pad(image,10,10);
        if(Engine.STAIRS.equals(id)){setThumb(image,id);return;}
        if(!x.has("preview")) {image.setVisibility(View.GONE);return;}
        try {
            Drawable d=ImageDecoder.decodeDrawable(ImageDecoder.createSource(getAssets(),x.optString("preview")));
            image.setImageDrawable(d);
            if(d instanceof AnimatedImageDrawable) {
                AnimatedImageDrawable a=(AnimatedImageDrawable)d;
                a.setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);a.start();playing=a;
                image.setContentDescription("Pausar o reproducir "+name(id));
                click(image,()->{if(a.isRunning())a.stop();else a.start();});
            }
        } catch(IOException e) {setThumb(image,id);}
    }
    LinearLayout exerciseRow(LinearLayout l,String id,String description,Runnable r) {
        LinearLayout item=row(l);pad(item,0,9);thumb(item,id,57);space(item,12);
        LinearLayout info=flex(item); title(info,name(id),16);space(info,4);
        note(info,description);add(item,icon("next",DIM),19,19);click(item,r);return item;
    }
}
