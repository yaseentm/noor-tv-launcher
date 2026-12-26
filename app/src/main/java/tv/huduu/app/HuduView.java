package tv.huduu.app;
import android.content.Context;import android.graphics.*;import android.view.*;import java.text.SimpleDateFormat;import java.util.*;import java.net.*;import java.io.*;import java.util.concurrent.*;
public final class HuduView extends View {
 interface Listener{void play();void previous();void next();void chooseSurah();void chooseReciter();void adhkar();void settings();}
 private Listener listener;private final Paint p=new Paint(3),t=new Paint(3);private Typeface ui,quran;private Bitmap photo;private final ExecutorService loader=Executors.newSingleThreadExecutor();private boolean loading=false;private int scene=0,focus=0;private long sceneAt=System.currentTimeMillis();private float dx=0,dy=0;
 private String city="إسطنبول",temp="7°",weather="غائم جزئياً",hijri="التاريخ الهجري",surah="سورة الرحمن",reciter="عبد الباسط عبد الصمد",status="جاري التهيئة";private String[] prayer={"01:06 PM","03:24 PM","05:42 PM","07:02 PM","05:51 AM"},words={"الرَّحْمَٰنُ","عَلَّمَ","الْقُرْآنَ"};private int active=-1;private boolean playing=false;
 private final String[] urls={"https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&fm=jpg&q=90&w=2400","https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&fm=jpg&q=90&w=2400","https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&fm=jpg&q=90&w=2400","https://images.unsplash.com/photo-1518837695005-2083093ee35b?auto=format&fit=crop&fm=jpg&q=90&w=2400"};
 public HuduView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);setFocusable(true);try{ui=Typeface.createFromAsset(c.getAssets(),"fonts/IBMPlexSansArabic-Regular.ttf");quran=Typeface.createFromAsset(c.getAssets(),"fonts/Amiri-Regular.ttf");}catch(Exception e){ui=Typeface.create("sans-serif-medium",Typeface.NORMAL);quran=Typeface.create("serif",Typeface.NORMAL);}loadPhoto();}
 void setListener(Listener l){listener=l;}void nextScene(){scene=(scene+1)%urls.length;sceneAt=System.currentTimeMillis();loadPhoto();}void setCity(String s){city=s;invalidate();}void setWeather(String a,String b){temp=a;weather=b;invalidate();}void setHijriDate(String s){hijri=s;invalidate();}void setPrayerTimes(String[] a){if(a!=null&&a.length>=5)for(int i=0;i<5;i++)prayer[i]=fmt(a[i]);invalidate();}
 void setReciterName(String s){reciter=s;invalidate();}void setStatus(String s){status=s;invalidate();}void setRecitation(String s,String q,String v,String[] w,int a,boolean pl){surah=s;reciter=q;status=v;words=w==null||w.length==0?new String[]{"بانتظار التلاوة"}:w;active=a;playing=pl;invalidate();}
 void setParallax(float x,float y){dx=Math.max(-16,Math.min(16,x));dy=Math.max(-9,Math.min(9,y));invalidate();}
 private String fmt(String s){try{String[] a=s.split(":");int h=Integer.parseInt(a[0]),m=Integer.parseInt(a[1]);return String.format(Locale.US,"%d:%02d %s",h%12==0?12:h%12,m,h>=12?"PM":"AM");}catch(Exception e){return s;}}
 private void loadPhoto(){if(loading)return;loading=true;final int requested=scene;loader.execute(()->{Bitmap b=null;HttpURLConnection con=null;File f=new File(getContext().getCacheDir(),"huduu_wall_"+requested+".jpg");try{if(f.exists()&&f.length()>10000)b=BitmapFactory.decodeFile(f.getAbsolutePath());if(b==null){con=(HttpURLConnection)new URL(urls[requested%urls.length]).openConnection();con.setConnectTimeout(12000);con.setReadTimeout(18000);con.setRequestProperty("User-Agent","HuduuTV/1.0");ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=con.getInputStream()){byte[] z=new byte[16384];int n;while((n=in.read(z))>0)out.write(z,0,n);}byte[] bytes=out.toByteArray();try(FileOutputStream o=new FileOutputStream(f)){o.write(bytes);}b=BitmapFactory.decodeByteArray(bytes,0,bytes.length);}}catch(Exception ignored){}finally{if(con!=null)con.disconnect();}Bitmap result=b;post(()->{loading=false;if(result!=null){if(photo!=null&&!photo.isRecycled())photo.recycle();photo=result;}invalidate();if(requested!=scene)loadPhoto();});});}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/1600f,getHeight()/900f);if(System.currentTimeMillis()-sceneAt>240000){scene=(scene+1)%urls.length;sceneAt=System.currentTimeMillis();loadPhoto();}background(c);drawClock(c);drawBrand(c);drawQuran(c);drawNextPrayer(c);drawPrayerStrip(c);drawNavigation(c);drawFocus(c);c.restore();postInvalidateDelayed(500);}
 private void background(Canvas c){if(photo!=null&&!photo.isRecycled()){c.save();c.translate(dx*.35f,dy*.3f);float s=Math.max(1600f/photo.getWidth(),900f/photo.getHeight());float w=photo.getWidth()*s,h=photo.getHeight()*s;RectF r=new RectF((1600-w)/2,(900-h)/2,(1600+w)/2,(900+h)/2);p.setColor(Color.WHITE);p.setAlpha(255);p.setFilterBitmap(true);c.drawBitmap(photo,null,r,p);c.restore();}else{p.setShader(new LinearGradient(0,0,0,900,0xFF0B2931,0xFF06161D,Shader.TileMode.CLAMP));c.drawRect(0,0,1600,900,p);p.setShader(null);}
  p.setShader(new LinearGradient(0,0,0,900,0xAA07151E,0x8807141B,Shader.TileMode.CLAMP));c.drawRect(0,0,1600,900,p);p.setShader(null);
  p.setShader(new LinearGradient(0,0,700,900,0x773E8D83,0x00000000,Shader.TileMode.CLAMP));c.drawRect(0,0,1600,900,p);p.setShader(null);
  // Ambient bokeh and warm horizon bloom
  p.setShader(new RadialGradient(1210,410,480,new int[]{0x55E9B77C,0x22C78D72,0x00000000},null,Shader.TileMode.CLAMP));c.drawCircle(1210,410,480,p);p.setShader(null);
  p.setShader(new RadialGradient(290,730,360,new int[]{0x4452A99B,0x00000000},null,Shader.TileMode.CLAMP));c.drawCircle(290,730,360,p);p.setShader(null);
  for(int i=0;i<22;i++){float x=(i*179+53)%1600,y=(i*97+31)%900;p.setColor(i%3==0?0x33F4D5A0:0x228DE4D2);c.drawCircle(x,y,(i%4)+1.5f,p);}
 }
 private void glass(Canvas c,float l,float top,float r,float b,float rad,boolean warm){int a=warm?0x704C3C2C:0x664C6C70;int z=warm?0x304F443A:0x284A6B70;p.setShader(new LinearGradient(l,top,r,b,new int[]{a,0x55485B68,z},new float[]{0,.5f,1},Shader.TileMode.CLAMP));c.drawRoundRect(l,top,r,b,rad,rad,p);p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setShader(new LinearGradient(l,top,r,b,0x99FFFFFF,warm?0x99D9B47A:0x6686C9BE,Shader.TileMode.CLAMP));c.drawRoundRect(l,top,r,b,rad,rad,p);p.setShader(null);p.setColor(0x55FFFFFF);p.setStrokeWidth(1);c.drawRoundRect(l+3,top+3,r-3,b-3,rad-3,rad-3,p);p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(l,top,l,b,0x22FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));c.drawRoundRect(l+5,top+5,r-5,top+Math.min(35,(b-top)*.2f),rad,rad,p);p.setShader(null);}
 private void txt(Canvas c,String s,float x,float y,float size,int color,Typeface face,Paint.Align align){t.setShader(null);t.setTypeface(face);t.setTextSize(size);t.setColor(color);t.setTextAlign(align);t.setStyle(Paint.Style.FILL);t.clearShadowLayer();c.drawText(s,x,y,t);}
 private void glowText(Canvas c,String s,float x,float y,float size){t.setTypeface(Typeface.create("sans-serif-thin",0));t.setTextSize(size);t.setTextAlign(Paint.Align.LEFT);t.setColor(0xFFFFE2B4);t.setShadowLayer(28,0,0,0x88E5A85D);c.drawText(s,x,y,t);t.clearShadowLayer();}
 private void drawClock(Canvas c){String now=new SimpleDateFormat("hh:mm",Locale.US).format(new Date());String ap=new SimpleDateFormat("a",Locale.US).format(new Date());glowText(c,now,92,398,242);txt(c,ap,525,394,34,0xFFEED7B0,ui,Paint.Align.LEFT);txt(c,new SimpleDateFormat("EEEE • dd MMMM yyyy",Locale.ENGLISH).format(new Date()),102,451,19,0xDDE9F1E9,ui,Paint.Align.LEFT);txt(c,hijri,102,481,17,0xBFE8E3D8,ui,Paint.Align.LEFT);
  glass(c,72,44,430,154,36,false);txt(c,temp,330,104,48,Color.WHITE,ui,Paint.Align.CENTER);txt(c,"☼",123,112,46,0xFFFFD17C,ui,Paint.Align.CENTER);txt(c,weather+" · "+city,246,136,17,0xFFE7E9E5,ui,Paint.Align.CENTER);
 }
 private void drawBrand(Canvas c){glass(c,1115,45,1530,208,40,true);txt(c,"هُدوء",1320,130,76,0xFFFFDDA2,Typeface.create("serif",Typeface.BOLD),Paint.Align.CENTER);txt(c,"مساحةٌ للسكينة",1320,171,21,0xFFEDE2D1,ui,Paint.Align.CENTER);txt(c,"✦",1320,67,22,0xFFFFD18C,ui,Paint.Align.CENTER);}
 private void drawQuran(Canvas c){glass(c,700,260,1530,545,42,false);txt(c,"وِردك الآن",1450,312,23,0xFFFFD69A,ui,Paint.Align.RIGHT);txt(c,"۞",755,326,40,0xFFE8C58B,quran,Paint.Align.CENTER);txt(c,surah,1450,357,32,Color.WHITE,quran,Paint.Align.RIGHT);txt(c,"القارئ · "+reciter,1450,392,18,0xCFE3EAE6,ui,Paint.Align.RIGHT);
  drawVerseWords(c,1110,462);
  txt(c,status,1450,510,15,0xBFE5D7C5,ui,Paint.Align.RIGHT);
  glass(c,728,390,812,472,28,true);txt(c,"‹",770,446,49,0xFFFFD58E,ui,Paint.Align.CENTER);
  glass(c,824,390,908,472,28,true);txt(c,playing?"Ⅱ":"▶",866,444,34,0xFFFFD58E,ui,Paint.Align.CENTER);
  glass(c,920,390,1004,472,28,true);txt(c,"›",962,446,49,0xFFFFD58E,ui,Paint.Align.CENTER);
  glass(c,1030,493,1450,503,5,false);p.setColor(0xFFFFC477);c.drawRoundRect(1030,493,active<0?1050:Math.min(1450,1030+active*18),503,5,5,p);
 }
 private int nextPrayerIndex(){Calendar now=Calendar.getInstance();int mins=now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE);for(int i=0;i<5;i++){int v=minutes(prayer[i]);if(v>mins)return i;}return 0;}
 private int minutes(String s){try{String[] a=s.trim().split(":");int h=Integer.parseInt(a[0]),m=Integer.parseInt(a[1].substring(0,2));boolean pm=s.toUpperCase(Locale.US).contains("PM");if(pm&&h<12)h+=12;if(!pm&&h==12)h=0;return h*60+m;}catch(Exception e){return 0;}}
 private String[] prayerNames={"الفجر","الظهر","العصر","المغرب","العشاء"};
 private String countdown(){Calendar now=Calendar.getInstance();int cur=now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE);int n=nextPrayerIndex();int target=minutes(prayer[n]);int delta=target-cur;if(delta<=0)delta+=1440;return String.format(Locale.US,"%02d:%02d متبقية",delta/60,delta%60);}
 private void drawVerseWords(Canvas c,float center,float baseline){
  if(words==null||words.length==0){txt(c,"استمع بقلبك",center,baseline,35,0xFFF7F1E6,quran,Paint.Align.CENTER);return;}
  float size=35,space=17,total=0;t.setTypeface(quran);t.setTextSize(size);
  for(String w:words)total+=t.measureText(w);total+=space*Math.max(0,words.length-1);
  float right=center+total/2;
  for(int i=0;i<words.length;i++){String w=words[i];float width=t.measureText(w);boolean on=i==active;float left=right-width;
   t.setTypeface(quran);t.setTextSize(size);t.setTextAlign(Paint.Align.RIGHT);t.setColor(on?0xFFFFD58D:0xFFF7F1E6);
   if(on){glass(c,left-7,baseline-38,right+7,baseline+12,12,true);t.setColor(0xFFFFE4B2);t.setShadowLayer(16,0,0,0xAAE9B36C);c.drawText(w,right,baseline,t);t.clearShadowLayer();}
   else c.drawText(w,right,baseline,t);
   right=left-space;
  }
 }

