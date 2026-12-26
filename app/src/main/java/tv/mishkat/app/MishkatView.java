package tv.mishkat.app;
import android.content.Context;import android.graphics.*;import android.view.*;import java.text.SimpleDateFormat;import java.util.*;import java.net.*;import java.io.*;import java.util.concurrent.*;
public final class MishkatView extends View {
 interface Listener{void play();void previous();void next();void chooseSurah();void chooseReciter();void settings();}
 private Listener listener;private final Paint p=new Paint(3),t=new Paint(3);private Typeface amiri,plex;private int scene=0;private float parallax=0,parallaxY=0;private int focus=0;private long sceneChangedAt=System.currentTimeMillis();private Bitmap photo;private final ExecutorService photoExecutor=Executors.newSingleThreadExecutor();private boolean photoLoading=false;private final String[] photoUrls={"https://images.unsplash.com/photo-1531266435049-6eed0d7763fe?auto=format&fit=crop&fm=jpg&q=88&w=2400","https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&fm=jpg&q=88&w=2400","https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&fm=jpg&q=88&w=2400"};private String city="إسطنبول",temp="--°",weather="الطقس المحلي",hijri="التاريخ الهجري",surah="سورة الملك",reciter="عبد الباسط عبد الصمد",status="";
 private String[] prayer={"01:06 PM","03:24 PM","05:42 PM","07:02 PM","05:51 AM"},verse={"تَبَارَكَ","الَّذِي","بِيَدِهِ","الْمُلْكُ"};private int active=-1;private boolean playing=false;
 public MishkatView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);setFocusable(true);loadPhoto();try{amiri=Typeface.createFromAsset(c.getAssets(),"fonts/Amiri-Regular.ttf");plex=Typeface.createFromAsset(c.getAssets(),"fonts/IBMPlexSansArabic-Regular.ttf");}catch(Exception ignored){amiri=Typeface.create("serif",0);plex=Typeface.create("sans-serif",0);}}
 void setListener(Listener l){listener=l;}void cycleScene(){scene=(scene+1)%3;sceneChangedAt=System.currentTimeMillis();loadPhoto();invalidate();}void setParallax(float x){parallax=x;invalidate();}void setParallax(float x,float y){parallax=x;parallaxY=y;invalidate();}void setCity(String s){city=s;invalidate();}void setHijriDate(String s){hijri=s;invalidate();}void setWeather(String a,String b){temp=a;weather=b;invalidate();}
 void setReciterName(String s){reciter=s;invalidate();}void setStatus(String s){status=s;invalidate();}
 void setPrayerTimes(String[] a){if(a!=null&&a.length>=5)for(int i=0;i<5;i++)prayer[i]=fmt(a[i]);invalidate();}
 private String fmt(String s){try{String[] a=s.split(":");int h=Integer.parseInt(a[0]),m=Integer.parseInt(a[1]);return String.format(Locale.US,"%d:%02d %s",h%12==0?12:h%12,m,h>=12?"PM":"AM");}catch(Exception e){return s;}}
 void setRecitation(String s,String q,String v,String[] w,int a,boolean pl){surah=s;reciter=q;status=v;verse=w==null||w.length==0?new String[]{"بانتظار التلاوة"}:w;active=a;playing=pl;invalidate();}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/1600f,getHeight()/900f);if(System.currentTimeMillis()-sceneChangedAt>300000L){scene=(scene+1)%3;sceneChangedAt=System.currentTimeMillis();loadPhoto();}scene(c);clock(c);foreground(c);top(c);player(c);dua(c);prayers(c);bottom(c);drawFocus(c);c.restore();postInvalidateDelayed(500);}
 private void loadPhoto(){
  if(photoLoading)return;photoLoading=true;final int requested=scene;
  photoExecutor.execute(()->{
   Bitmap loaded=null;HttpURLConnection conn=null;File cache=new File(getContext().getCacheDir(),"mishkat_wallpaper_"+requested+".jpg");
   try{
    if(cache.isFile()&&cache.length()>12000)loaded=BitmapFactory.decodeFile(cache.getAbsolutePath());
    if(loaded==null){
     URL u=new URL(photoUrls[requested%photoUrls.length]);conn=(HttpURLConnection)u.openConnection();conn.setConnectTimeout(12000);conn.setReadTimeout(18000);conn.setInstanceFollowRedirects(true);conn.setRequestProperty("User-Agent","MishkatAndroidTV/1.0");conn.connect();
     ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(InputStream in=new BufferedInputStream(conn.getInputStream())){byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1)bytes.write(buf,0,n);}
     byte[] data=bytes.toByteArray();if(data.length>12000){File tmp=new File(cache.getAbsolutePath()+".tmp");try(FileOutputStream out=new FileOutputStream(tmp)){out.write(data);out.flush();}if(tmp.renameTo(cache)){}}
     loaded=BitmapFactory.decodeByteArray(data,0,data.length);
    }
   }catch(Exception ignored){}finally{if(conn!=null)conn.disconnect();}
   final Bitmap result=loaded;post(()->{photoLoading=false;if(result!=null){if(photo!=null&&!photo.isRecycled())photo.recycle();photo=result;}invalidate();if(requested!=scene)loadPhoto();});
  });
 }
 private void scene(Canvas c){
  if(photo!=null&&!photo.isRecycled()){
   c.save();c.translate(parallax*.35f,parallaxY*.25f);
   float scale=Math.max(1600f/photo.getWidth(),900f/photo.getHeight());
   float dw=photo.getWidth()*scale,dh=photo.getHeight()*scale;
   RectF dst=new RectF((1600-dw)/2,(900-dh)/2,(1600+dw)/2,(900+dh)/2);
   p.setAlpha(255);p.setColor(Color.WHITE);p.setFilterBitmap(true);p.setDither(true);c.drawBitmap(photo,null,dst,p);
   // Soft cinematic shading keeps white typography legible without flattening the photograph.
   p.setShader(new LinearGradient(0,0,0,430,0x44101A32,0x00000000,Shader.TileMode.CLAMP));c.drawRect(0,0,1600,430,p);p.setShader(null);
   p.setShader(new LinearGradient(0,560,0,900,0x00071425,0x99071425,Shader.TileMode.CLAMP));c.drawRect(0,560,1600,900,p);p.setShader(null);
   c.restore();
  }else{
   p.setShader(new LinearGradient(0,0,0,900,0xFF17253D,0xFF091321,Shader.TileMode.CLAMP));c.drawRect(0,0,1600,900,p);p.setShader(null);
   t.setTypeface(Typeface.create("sans-serif",0));t.setTextAlign(Paint.Align.CENTER);t.setTextSize(30);t.setColor(0xCCFFFFFF);c.drawText("جارٍ تحميل الخلفية الطبيعية…",800,460,t);
  }
 }
  private void clock(Canvas c){
  String time=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());
  c.save();c.translate(parallax*.55f,parallaxY*.25f);
  t.setTypeface(Typeface.create("sans-serif-thin",0));t.setTextSize(292);t.setTextAlign(Paint.Align.CENTER);t.setStyle(Paint.Style.FILL);
  t.setShader(new LinearGradient(0,90,0,365,0xBFFFFFFF,0x55E9D8D2,Shader.TileMode.CLAMP));t.setShadowLayer(20,0,7,0x66FFFFFF);
  c.drawText(time,820,340,t);t.clearShadowLayer();t.setShader(null);
  t.setStyle(Paint.Style.STROKE);t.setStrokeWidth(2.4f);t.setColor(0xCCFFFFFF);c.drawText(time,820,340,t);t.setStyle(Paint.Style.FILL);
  // subtle glass shine inside the numerals
  t.setTextSize(292);t.setColor(0x22FFFFFF);c.drawText(time,820,336,t);
  c.restore();
 }
  private void foreground(Canvas c){
  if(photo==null||photo.isRecycled())return;
  // Re-draw the real photograph through a mountain-shaped foreground mask,
  // so the live clock appears to pass behind the mountain ridge.
  c.save();c.translate(parallax*1.15f,parallaxY*.6f);
  Path ridge=new Path();ridge.moveTo(0,550);ridge.lineTo(150,500);ridge.lineTo(270,450);ridge.lineTo(390,420);ridge.lineTo(500,365);ridge.lineTo(610,315);ridge.lineTo(700,345);ridge.lineTo(790,385);ridge.lineTo(900,415);ridge.lineTo(1030,420);ridge.lineTo(1150,390);ridge.lineTo(1280,425);ridge.lineTo(1410,475);ridge.lineTo(1600,535);ridge.lineTo(1600,900);ridge.lineTo(0,900);ridge.close();
  c.save();c.clipPath(ridge);
  float scale=Math.max(1600f/photo.getWidth(),900f/photo.getHeight());float dw=photo.getWidth()*scale,dh=photo.getHeight()*scale;RectF dst=new RectF((1600-dw)/2,(900-dh)/2,(1600+dw)/2,(900+dh)/2);
  p.setAlpha(255);p.setColor(Color.WHITE);p.setFilterBitmap(true);c.drawBitmap(photo,null,dst,p);
  c.restore();
  // foreground edge catches a subtle cool rim light, avoiding a flat vector silhouette
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);p.setColor(0x557DA2C7);c.drawPath(ridge,p);p.setStyle(Paint.Style.FILL);
  c.restore();
 }
 private void mosque(Canvas c,float x,float y,float s){
  c.save();c.translate(x,y);c.scale(s,s);
  p.setColor(0xFF172338);c.drawRect(-125,-34,125,10,p);c.drawRoundRect(-95,-72,95,8,22,22,p);
  p.setColor(0xFFFFC56F);for(int i=-2;i<=2;i++){c.drawRoundRect(i*36-9,-48,i*36+9,-12,9,9,p);}
  p.setColor(0xFF18243A);p.setShader(new LinearGradient(0,-112,0,-55,0xFF34415A,0xFF172338,Shader.TileMode.CLAMP));c.drawOval(-53,-118,53,-55,p);p.setShader(null);
  p.setColor(0xFFFFD18A);c.drawRect(-2,-170,2,-105,p);c.drawCircle(0,-174,5,p);
  for(int i=-1;i<=1;i++){float tx=i*102;p.setColor(0xFF172338);c.drawRect(tx-7,-155,tx+7,-35,p);c.drawRect(tx-13,-155,tx+13,-148,p);c.drawCircle(tx,-158,8,p);p.setColor(0xFFFFD18A);c.drawRect(tx-2,-142,tx+2,-58,p);}
  c.restore();
 }
  private void top(Canvas c){
  glass(c,95,28,375,140,52);t.setTypeface(plex);t.setTextAlign(Paint.Align.LEFT);t.setTextSize(45);t.setColor(Color.WHITE);c.drawText("☀  "+temp,132,88,t);t.setTypeface(Typeface.create("sans-serif",0));t.setTextSize(18);c.drawText(city+" · "+weather,134,119,t);
  t.setTextAlign(Paint.Align.RIGHT);t.setTextSize(25);t.setColor(Color.WHITE);c.drawText(new SimpleDateFormat("dd MMMM yyyy",Locale.ENGLISH).format(new Date()),1325,62,t);t.setTypeface(Typeface.create(plex,Typeface.BOLD));t.setTextSize(31);c.drawText(new SimpleDateFormat("EEEE",new Locale("ar")).format(new Date()),1495,67,t);p.setColor(0xFFE9BD72);c.drawRect(1378,36,1381,101,p);t.setTypeface(plex);t.setTextSize(19);t.setColor(0xFFE9E9EF);c.drawText(hijri,1325,99,t);
 }
 private void player(Canvas c){
  glass(c,225,397,1390,550,42);p.setColor(0x77FFFFFF);c.drawRect(397,423,399,525,p);c.drawRect(1147,423,1149,525,p);
  t.setTextAlign(Paint.Align.CENTER);t.setTypeface(Typeface.create(amiri,Typeface.BOLD));t.setTextSize(38);t.setColor(0xFFF4C66F);c.drawText(surah,770,445,t);
  t.setTypeface(amiri);float size=29;t.setTextSize(size);float total=0;for(String w:verse)total+=t.measureText(w+"  ");if(total>680){size*=680/total;t.setTextSize(size);}float x=770+Math.min(total,680)/2;
  for(int i=0;i<verse.length;i++){String w=verse[i];float ww=t.measureText(w+"  ");x-=ww;if(i==active){p.setColor(0x66E9BD72);c.drawRoundRect(x-4,463,x+ww,505,10,10,p);t.setColor(0xFFFFD987);}else t.setColor(Color.WHITE);c.drawText(w,x,493,t);}
  t.setTextSize(17);t.setColor(0xFFCED3DC);t.setTypeface(plex);c.drawText(reciter,770,530,t);
  book(c,310,475,1.1f);control(c,1192,475,0);p.setColor(0x44FFFFFF);c.drawCircle(1272,475,41,p);t.setTextSize(43);t.setColor(Color.WHITE);c.drawText(playing?"Ⅱ":"▶",1272,491,t);control(c,1350,475,1);
  if(status.contains("تعذر")){t.setTextSize(14);t.setColor(0xFFFFB2A4);c.drawText(status,770,547,t);}
 }
 private void book(Canvas c,float x,float y,float s){p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);Path a=new Path();a.moveTo(x-30*s,y-22*s);a.quadTo(x-8*s,y-30*s,x,y-16*s);a.lineTo(x,y+26*s);a.quadTo(x-15*s,y+13*s,x-30*s,y+19*s);a.close();c.drawPath(a,p);Path b=new Path();b.moveTo(x+30*s,y-22*s);b.quadTo(x+8*s,y-30*s,x,y-16*s);b.lineTo(x,y+26*s);b.quadTo(x+15*s,y+13*s,x+30*s,y+19*s);b.close();c.drawPath(b,p);p.setStyle(Paint.Style.FILL);}
 private void control(Canvas c,float x,float y,int type){p.setColor(Color.WHITE);Path a=new Path();if(type==0){a.moveTo(x+12,y-17);a.lineTo(x-14,y);a.lineTo(x+12,y+17);}else{a.moveTo(x-12,y-17);a.lineTo(x+14,y);a.lineTo(x-12,y+17);}a.close();c.drawPath(a,p);}
 private void dua(Canvas c){p.setColor(0xFFE8B967);c.drawRect(460,582,610,585,p);c.drawRect(990,582,1140,585,p);t.setTextAlign(Paint.Align.CENTER);t.setTypeface(amiri);t.setTextSize(30);t.setColor(Color.WHITE);c.drawText("اللهم إني أسألك رضاك والجنة",800,595,t);}
 private int nextVisiblePrayer(){try{java.text.SimpleDateFormat f=new java.text.SimpleDateFormat("h:mm a",Locale.US);String now=new SimpleDateFormat("h:mm a",Locale.US).format(new Date());Date current=f.parse(now);for(int i=0;i<3;i++){Date d=f.parse(prayer[i]);if(d!=null&&current!=null&&d.after(current))return i;}}catch(Exception ignored){}return 0;}
 private void prayers(Canvas c){int next=nextVisiblePrayer();String[] n={"الظهر","العصر","المغرب"};int[] x={288,610,1044},w={284,394,284},ix={0,1,2};for(int i=0;i<3;i++){glass(c,x[i],628,x[i]+w[i],754,40);if(i==next){p.setColor(0x66E9BD72);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawRoundRect(x[i],628,x[i]+w[i],754,40,40,p);p.setStyle(Paint.Style.FILL);}t.setTextAlign(Paint.Align.CENTER);t.setTypeface(Typeface.create(amiri,Typeface.BOLD));t.setTextSize(29);t.setColor(i==next?0xFFFFD37E:Color.WHITE);c.drawText(n[i],x[i]+w[i]/2,672,t);t.setTypeface(plex);t.setTextSize(28);c.drawText(prayer[ix[i]],x[i]+w[i]/2,715,t);if(i==next){t.setTextSize(15);t.setColor(0xFFFFD990);c.drawText("الصلاة القادمة",x[i]+w[i]/2,741,t);}t.setTextSize(43);c.drawText(i==2?"☾":"۞",x[i]+45,711,t);}}
 private void bottom(Canvas c){int[] x={682,800,918};for(int i=0;i<3;i++){glass(c,x[i]-39,783,x[i]+39,861,40);t.setTextAlign(Paint.Align.CENTER);t.setTextSize(42);t.setColor(Color.WHITE);t.setTypeface(Typeface.create("sans-serif",0));if(i==0)book(c,x[i],822,.62f);else if(i==1){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(x[i],821,15,p);c.drawCircle(x[i],821,5,p);p.setStyle(Paint.Style.FILL);}else{c.drawCircle(x[i],811,9,p);p.setColor(Color.WHITE);c.drawOval(x[i]-15,821,x[i]+15,846,p);}}}
 private void glass(Canvas c,float l,float top,float r,float b,float rad){p.setShader(new LinearGradient(l,top,r,b,new int[]{0x663B4A65,0x3D485873,0x29202B43},new float[]{0f,.48f,1f},Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);p.setShadowLayer(22,0,9,0x55000000);c.drawRoundRect(l,top,r,b,rad,rad,p);p.clearShadowLayer();p.setShader(null);p.setColor(0x77FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);c.drawRoundRect(l,top,r,b,rad,rad,p);p.setColor(0x66FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);c.drawRoundRect(l+3,top+3,r-3,b-3,rad-3,rad-3,p);p.setStyle(Paint.Style.FILL);p.setColor(0x55FFFFFF);p.setStrokeWidth(1.2f);c.drawLine(l+rad,top+2,r-rad,top+2,p);p.setColor(0x22FFFFFF);c.drawRoundRect(l+8,top+7,r-8,top+Math.min(18,(b-top)*.16f),rad,rad,p);}
 private void drawFocus(Canvas c){
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0xFFFFD47A);
  if(focus==0)c.drawRoundRect(1148,425,1392,530,28,28,p);
  else if(focus==1)c.drawRoundRect(286,626,576,756,42,42,p);
  else if(focus==2)c.drawRoundRect(608,626,1005,756,42,42,p);
  else if(focus==3)c.drawRoundRect(1042,626,1332,756,42,42,p);
  else if(focus==4)c.drawRoundRect(641,782,759,864,42,42,p);
  else if(focus==5)c.drawRoundRect(760,782,879,864,42,42,p);
  else c.drawRoundRect(880,782,999,864,42,42,p);
  p.setStyle(Paint.Style.FILL);
 }
 @Override public boolean onKeyDown(int keyCode,KeyEvent event){
  if(keyCode==KeyEvent.KEYCODE_DPAD_LEFT||keyCode==KeyEvent.KEYCODE_DPAD_RIGHT){
   int d=keyCode==KeyEvent.KEYCODE_DPAD_RIGHT?1:-1;focus=(focus+d+7)%7;invalidate();return true;
  }
  if(keyCode==KeyEvent.KEYCODE_DPAD_UP){focus=focus<4?4:Math.max(0,focus-4);invalidate();return true;}
  if(keyCode==KeyEvent.KEYCODE_DPAD_DOWN){focus=focus>=4?0:Math.min(6,focus+4);invalidate();return true;}
  if(keyCode==KeyEvent.KEYCODE_DPAD_CENTER||keyCode==KeyEvent.KEYCODE_ENTER||keyCode==KeyEvent.KEYCODE_NUMPAD_ENTER){
   if(listener!=null){if(focus==0)listener.play();else if(focus==1)listener.chooseSurah();else if(focus==2)listener.settings();else if(focus==3)listener.chooseReciter();else if(focus==4)listener.chooseSurah();else if(focus==5)listener.settings();else listener.chooseReciter();}
   return true;
  }
  return super.onKeyDown(keyCode,event);
 }
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_UP)return true;float x=e.getX()*1600/getWidth(),y=e.getY()*900/getHeight();if(y>780&&x>640&&x<760){if(listener!=null)listener.chooseSurah();}else if(y>780&&x>=760&&x<875){cycleScene();}else if(y>780&&x>=875&&x<1000){if(listener!=null)listener.chooseReciter();}else if(y>395&&y<555&&x>1145){if(x<1230){if(listener!=null)listener.previous();}else if(x<1320){if(listener!=null)listener.play();}else if(listener!=null)listener.next();}else if(y<150&&x<400){scene=(scene+1)%3;invalidate();}else if(y>625&&y<760&&listener!=null)listener.settings();performClick();return true;}
 @Override public boolean performClick(){super.performClick();return true;}
}