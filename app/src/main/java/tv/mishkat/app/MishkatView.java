package tv.mishkat.app;
import android.content.Context;import android.graphics.*;import android.view.*;import android.os.SystemClock;import java.io.InputStream;import java.text.SimpleDateFormat;import java.util.*;
public final class MishkatView extends View {
 interface Listener{void play();void previous();void next();void chooseSurah();void chooseReciter();void settings();}
 private Listener listener;private final Paint p=new Paint(3),t=new Paint(3);private Bitmap wallpaper;private Typeface amiri,amiriBold,plex,clockTypeface,noorLight,noorRegular,noorBold;private int scene=0;private float parallax=0,parallaxY=0;private int focus=0;private long sceneChangedAt=System.currentTimeMillis();private long animStart=SystemClock.uptimeMillis();private String city="إسطنبول",temp="--°",weather="الطقس المحلي",hijri="التاريخ الهجري",surah="سورة الملك",reciter="عبد الباسط عبد الصمد",status="";
 private String[] prayer={"05:51 AM","01:06 PM","03:24 PM","05:42 PM","07:02 PM"},verse={"تَبَارَكَ","الَّذِي","بِيَدِهِ","الْمُلْكُ"};private int active=-1;private boolean playing=false;
 public MishkatView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);setFocusable(true);try{amiri=Typeface.createFromAsset(c.getAssets(),"fonts/Amiri-Regular.ttf");amiriBold=Typeface.create(amiri,Typeface.BOLD);plex=Typeface.createFromAsset(c.getAssets(),"fonts/IBMPlexSansArabic-Regular.ttf");noorLight=Typeface.createFromAsset(c.getAssets(),"fonts/Tajawal-Light.ttf");noorRegular=Typeface.createFromAsset(c.getAssets(),"fonts/Tajawal-Regular.ttf");noorBold=Typeface.createFromAsset(c.getAssets(),"fonts/Tajawal-Bold.ttf");clockTypeface=Typeface.createFromAsset(c.getAssets(),"fonts/Montserrat-Bold.ttf");}catch(Exception ignored){amiri=Typeface.create("serif",Typeface.NORMAL);amiriBold=Typeface.create(amiri,Typeface.BOLD);plex=Typeface.create("sans-serif",Typeface.NORMAL);noorLight=Typeface.create("sans-serif-light",Typeface.NORMAL);noorRegular=Typeface.create("sans-serif",Typeface.NORMAL);noorBold=Typeface.create("sans-serif",Typeface.BOLD);clockTypeface=Typeface.create("sans-serif",Typeface.BOLD);}try(InputStream in=c.getAssets().open("wallpapers/sakoon-sunset.jpg")){wallpaper=BitmapFactory.decodeStream(in);}catch(Exception ignored){}}
 void setListener(Listener l){listener=l;}void cycleScene(){scene=(scene+1)%3;sceneChangedAt=System.currentTimeMillis();invalidate();}void setParallax(float x){parallax=x;invalidate();}void setParallax(float x,float y){parallax=x;parallaxY=y;invalidate();}void setCity(String s){city=s;invalidate();}void setHijriDate(String s){hijri=s;invalidate();}void setWeather(String a,String b){temp=a;weather=b;invalidate();}
 void setReciterName(String s){reciter=s;invalidate();}void setStatus(String s){status=s;invalidate();}
 void setPrayerTimes(String[] a){if(a!=null&&a.length>=5){int[] order={4,0,1,2,3};for(int i=0;i<5;i++)prayer[i]=fmt(a[order[i]]);}invalidate();}
 private String fmt(String s){try{String[] a=s.split(":");int h=Integer.parseInt(a[0]),m=Integer.parseInt(a[1]);return String.format(Locale.US,"%d:%02d %s",h%12==0?12:h%12,m,h>=12?"PM":"AM");}catch(Exception e){return s;}}
 void setRecitation(String s,String q,String v,String[] w,int a,boolean pl){surah=s;reciter=q;status=v;verse=w==null||w.length==0?new String[]{"بانتظار التلاوة"}:w;active=a;playing=pl;invalidate();}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();float scale=Math.min(getWidth()/1600f,getHeight()/900f);c.translate((getWidth()-1600f*scale)/2f,(getHeight()-900f*scale)/2f);c.scale(scale,scale);if(System.currentTimeMillis()-sceneChangedAt>300000L){scene=(scene+1)%3;sceneChangedAt=System.currentTimeMillis();}scene(c);clock(c);top(c);player(c);dua(c);prayers(c);bottom(c);drawFocus(c);c.restore();postInvalidateDelayed(32);}
 // Photo-first scene: the wallpaper is decoded from assets and scaled with center-crop for TV aspect ratios.
 private void scene(Canvas c){
  if(wallpaper!=null&&!wallpaper.isRecycled()){
   float sw=1600f/wallpaper.getWidth(),sh=900f/wallpaper.getHeight(),scale=Math.max(sw,sh);
   float dw=wallpaper.getWidth()*scale,dh=wallpaper.getHeight()*scale;
   RectF dst=new RectF((1600f-dw)/2f,(900f-dh)/2f,(1600f+dw)/2f,(900f+dh)/2f);
   p.setFilterBitmap(true);p.setDither(true);c.drawBitmap(wallpaper,null,dst,p);
   p.setShader(new LinearGradient(0,0,0,900,new int[]{0x33061120,0x11061120,0x44061120},new float[]{0f,.52f,1f},Shader.TileMode.CLAMP));c.drawRect(0,0,1600,900,p);p.setShader(null);
  }else{
   p.setShader(new LinearGradient(0,0,0,900,0xFF15243A,0xFF071522,Shader.TileMode.CLAMP));c.drawRect(0,0,1600,900,p);p.setShader(null);
  }
 }
  private void clock(Canvas c){
  String time=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());
  c.save();c.translate(parallax*.55f,parallaxY*.25f);
  float phase=(float)((SystemClock.uptimeMillis()-animStart)/1000.0);float breathe=1f+0.006f*(float)Math.sin(phase*0.75f);c.translate(820,285);c.scale(breathe,breathe);c.translate(-820,-285);
  // Premium animated glass surface behind the main clock.
  float glassPulse=(float)(0.5+0.5*Math.sin(phase*0.62f));
  RectF clockGlass=new RectF(420,62,1220,426);
  p.setStyle(Paint.Style.FILL);
  p.setShader(new LinearGradient(420,62,1220,426,new int[]{0x3EFFFFFF,0x1FFFFFFF,0x18D9E7FF,0x2AFFFFFF},new float[]{0f,.36f,.72f,1f},Shader.TileMode.CLAMP));
  p.setShadowLayer(34+5*glassPulse,0,13,0x5537A9D5);
  c.drawRoundRect(clockGlass,48,48,p);p.clearShadowLayer();p.setShader(null);
  p.setShader(new LinearGradient(420,62,420,426,0x44FFFFFF,0x08FFFFFF,Shader.TileMode.CLAMP));
  c.drawRoundRect(clockGlass,48,48,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);
  p.setColor((int)(0x66+0x35*glassPulse)<<24|0x00FFFFFF);
  c.drawRoundRect(clockGlass,48,48,p);
  p.setStrokeWidth(1f);p.setColor(0x44FFFFFF);
  c.drawRoundRect(new RectF(428,70,1212,418),42,42,p);p.setStyle(Paint.Style.FILL);
  // A slow diagonal highlight glides across the glass without distracting from the digits.
  float shineX=420+((phase*92f)%1120f)-420;
  p.save();
  Path glassClip=new Path();glassClip.addRoundRect(clockGlass,48,48,Path.Direction.CW);c.clipPath(glassClip);
  p.setShader(new LinearGradient(shineX-180,90,shineX+180,390,new int[]{0x00FFFFFF,0x16FFFFFF,0x00FFFFFF},null,Shader.TileMode.CLAMP));
  c.drawRect(420,62,1220,426,p);p.setShader(null);p.restore();
  t.setTypeface(clockTypeface);t.setTextScaleX(.94f);t.setTextSize(310);t.setTextAlign(Paint.Align.CENTER);t.setStyle(Paint.Style.FILL);
  t.setShader(new LinearGradient(0,75,0,390,0xF5FFFFFF,0xBDE9D8F4,Shader.TileMode.CLAMP));t.setShadowLayer(30+5*(float)Math.sin(phase*0.8f),0,6,0x99FFFFFF);
  c.drawText(time,820,340,t);t.clearShadowLayer();t.setShader(null);
  t.setStyle(Paint.Style.STROKE);t.setStrokeWidth(1.4f);t.setColor(0xCCFFFFFF);c.drawText(time,820,340,t);t.setStyle(Paint.Style.FILL);
  // subtle glass shine inside the numerals
  t.setTextSize(292);t.setColor(0x22FFFFFF);c.drawText(time,820,336,t);
  c.restore();
 }
  private void foreground(Canvas c){
  c.save();c.translate(parallax*1.35f,parallaxY*.75f);
  // near ridge overlaps the lower clock digits, creating true foreground masking
  Path m=new Path();m.moveTo(0,550);m.lineTo(115,490);m.lineTo(230,445);m.lineTo(345,420);m.lineTo(470,355);m.lineTo(560,320);m.lineTo(655,340);m.lineTo(750,385);m.lineTo(860,420);m.lineTo(990,425);m.lineTo(1100,405);m.lineTo(1210,430);m.lineTo(1335,470);m.lineTo(1460,515);m.lineTo(1600,545);m.lineTo(1600,635);m.lineTo(0,635);m.close();
  p.setShader(new LinearGradient(0,315,0,640,0xFF1A2638,0xFF071522,Shader.TileMode.CLAMP));c.drawPath(m,p);p.setShader(null);
  Path edge=new Path();edge.moveTo(345,420);edge.lineTo(470,355);edge.lineTo(560,320);edge.lineTo(655,340);edge.lineTo(750,385);edge.lineTo(860,420);edge.lineTo(990,425);edge.lineTo(1100,405);edge.lineTo(1210,430);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);p.setColor(0x7799B5D1);c.drawPath(edge,p);p.setStyle(Paint.Style.FILL);
  // foreground rock banks frame the lake without covering the prayer cards
  Path left=new Path();left.moveTo(0,690);left.lineTo(95,660);left.lineTo(165,680);left.lineTo(235,745);left.lineTo(320,900);left.lineTo(0,900);left.close();p.setShader(new LinearGradient(0,660,240,900,0xFF202B38,0xFF080F19,Shader.TileMode.CLAMP));c.drawPath(left,p);p.setShader(null);
  Path right=new Path();right.moveTo(1600,700);right.lineTo(1510,675);right.lineTo(1455,720);right.lineTo(1390,900);right.lineTo(1600,900);right.close();p.setColor(0xFF0A1622);c.drawPath(right,p);
  // lantern in the left foreground
  p.setColor(0xFF101A27);c.drawRoundRect(88,490,172,650,12,12,p);p.setColor(0xFFD7A85B);c.drawRoundRect(98,510,162,626,8,8,p);
  p.setShader(new RadialGradient(130,566,86,0xBBFFD47A,0x00FFD47A,Shader.TileMode.CLAMP));c.drawCircle(130,566,86,p);p.setShader(null);
  p.setColor(0xFFFFD88A);p.setStrokeWidth(3);c.drawLine(108,520,108,620,p);c.drawLine(152,520,152,620,p);c.drawLine(100,520,160,520,p);c.drawLine(100,620,160,620,p);
  if(scene==2){p.setColor(0xFF091C1D);for(int i=0;i<8;i++){float x=1180+i*56;Path tree=new Path();tree.moveTo(x,620);tree.lineTo(x+24,500-(i%3)*22);tree.lineTo(x+49,620);tree.close();c.drawPath(tree,p);c.drawRect(x+21,610,x+28,680,p);}}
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
  glass(c,95,28,375,140,52);t.setTypeface(noorRegular);t.setTextAlign(Paint.Align.LEFT);t.setTextSize(45);t.setColor(Color.WHITE);c.drawText("☀  "+temp,132,88,t);t.setTypeface(noorLight);t.setTextSize(18);c.drawText(city+" · "+weather,134,119,t);
  t.setTextAlign(Paint.Align.RIGHT);t.setTextSize(25);t.setColor(Color.WHITE);c.drawText(new SimpleDateFormat("dd MMMM yyyy",Locale.ENGLISH).format(new Date()),1325,62,t);t.setTypeface(noorBold);t.setTextSize(31);c.drawText(new SimpleDateFormat("EEEE",new Locale("ar")).format(new Date()),1495,67,t);p.setColor(0xFFE9BD72);c.drawRect(1378,36,1381,101,p);t.setTypeface(noorLight);t.setTextSize(19);t.setColor(0xFFE9E9EF);c.drawText(hijri,1325,99,t);
 }
 private void player(Canvas c){
  glass(c,225,397,1390,550,42);p.setColor(0x77FFFFFF);c.drawRect(397,423,399,525,p);c.drawRect(1147,423,1149,525,p);
  t.setTextAlign(Paint.Align.CENTER);t.setTypeface(amiriBold);t.setTextSize(38);t.setColor(0xFFF4C66F);c.drawText(surah,770,445,t);
  t.setTypeface(amiri);float size=29;t.setTextSize(size);float total=0;for(String w:verse)total+=t.measureText(w+"  ");if(total>680){size*=680/total;t.setTextSize(size);}float x=770+Math.min(total,680)/2;
  for(int i=0;i<verse.length;i++){String w=verse[i];float ww=t.measureText(w+"  ");x-=ww;if(i==active){p.setColor(0x66E9BD72);c.drawRoundRect(x-4,463,x+ww,505,10,10,p);t.setColor(0xFFFFD987);}else t.setColor(Color.WHITE);c.drawText(w,x,493,t);}
  t.setTextSize(19);t.setColor(0xFFE7D9C2);t.setTypeface(noorRegular);c.drawText("القارئ: "+reciter,770,536,t);
  book(c,310,475,1.1f);control(c,1192,475,0);p.setColor(0x44FFFFFF);c.drawCircle(1272,475,41,p);t.setTextSize(43);t.setColor(Color.WHITE);c.drawText(playing?"Ⅱ":"▶",1272,491,t);control(c,1350,475,1);
  if(status.contains("تعذر")){t.setTextSize(14);t.setColor(0xFFFFB2A4);c.drawText(status,770,547,t);}
 }
 private void book(Canvas c,float x,float y,float s){p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);Path a=new Path();a.moveTo(x-30*s,y-22*s);a.quadTo(x-8*s,y-30*s,x,y-16*s);a.lineTo(x,y+26*s);a.quadTo(x-15*s,y+13*s,x-30*s,y+19*s);a.close();c.drawPath(a,p);Path b=new Path();b.moveTo(x+30*s,y-22*s);b.quadTo(x+8*s,y-30*s,x,y-16*s);b.lineTo(x,y+26*s);b.quadTo(x+15*s,y+13*s,x+30*s,y+19*s);b.close();c.drawPath(b,p);p.setStyle(Paint.Style.FILL);}
 private void control(Canvas c,float x,float y,int type){p.setColor(Color.WHITE);Path a=new Path();if(type==0){a.moveTo(x+12,y-17);a.lineTo(x-14,y);a.lineTo(x+12,y+17);}else{a.moveTo(x-12,y-17);a.lineTo(x+14,y);a.lineTo(x-12,y+17);}a.close();c.drawPath(a,p);}
 private void dua(Canvas c){p.setColor(0xFFE8B967);c.drawRect(460,582,610,585,p);c.drawRect(990,582,1140,585,p);t.setTextAlign(Paint.Align.CENTER);t.setTypeface(noorRegular);t.setTextSize(31);t.setColor(Color.WHITE);t.setShadowLayer(8,0,2,0xAA000000);c.drawText("اللهم إني أسألك رضاك والجنة",800,595,t);t.clearShadowLayer();}
 private int prayerMinutes(String value){
  try{String v=value.trim().toUpperCase(Locale.US);boolean pm=v.contains("PM");v=v.replace("AM","").replace("PM","").trim();String[] a=v.split(":");int h=Integer.parseInt(a[0]),m=Integer.parseInt(a[1]);if(pm&&h<12)h+=12;if(!pm&&h==12)h=0;return h*60+m;}catch(Exception e){return -1;}
 }
 private int[] prayerSlots(){
  Calendar now=Calendar.getInstance();int minute=now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE);
  int next=0;while(next<5&&prayerMinutes(prayer[next])<=minute)next++;
  if(next==5)next=0;
  int previous=(next+4)%5,after=(next+1)%5;
  return new int[]{previous,next,after};
 }
 private void prayers(Canvas c){
  int[] slots=prayerSlots();String[] names={"الفجر","الظهر","العصر","المغرب","العشاء"};
  // Previous and next-upcoming prayers are deliberately quieter and smaller.
  drawPrayerCard(c,slots[0],names,300,684,260,108,false,"الصلاة السابقة");
  drawPrayerCard(c,slots[1],names,610,662,380,132,true,"الصلاة القادمة");
  drawPrayerCard(c,slots[2],names,1040,684,260,108,false,"الصلاة التالية");
 }
 private void drawPrayerCard(Canvas c,int index,String[] names,float x,float y,float w,float h,boolean highlighted,String subtitle){
  float r=highlighted?34:30;
  p.setShader(new LinearGradient(x,y,x+w,y+h,highlighted?new int[]{0xB84D4A43,0x995A5147,0x88505A68}:new int[]{0x66333E52,0x55303B4E,0x44303A4B},null,Shader.TileMode.CLAMP));
  float pulse=highlighted?(float)(0.5+0.5*Math.sin(SystemClock.uptimeMillis()/850.0)):0f;p.setStyle(Paint.Style.FILL);p.setShadowLayer(highlighted?26+10*pulse:12,0,8,highlighted?0x66E9B967:0x44020A18);c.drawRoundRect(x,y,x+w,y+h,r,r,p);p.clearShadowLayer();p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(highlighted?2.8f:1.6f);p.setColor(highlighted?(int)(0x99+(0x55*pulse))<<24|0x00F0C477:0x779BAABD);c.drawRoundRect(x,y,x+w,y+h,r,r,p);p.setStyle(Paint.Style.FILL);
  t.setTextAlign(Paint.Align.CENTER);t.setTypeface(noorBold);t.setTextSize(highlighted?31:24);t.setColor(highlighted?0xFFFFD98A:0xD8E8EDF5);c.drawText(names[index],x+w/2,y+(highlighted?43:37),t);
  t.setTypeface(clockTypeface);t.setTextSize(highlighted?30:22);t.setColor(highlighted?Color.WHITE:0xBBDDE3EB);c.drawText(prayer[index],x+w/2,y+(highlighted?83:69),t);
  if(highlighted){
   t.setTypeface(noorLight);t.setTextSize(16);t.setColor(0xFFFFD990);c.drawText(subtitle,x+w/2,y+111,t);
  }else{
   t.setTypeface(noorLight);t.setTextSize(14);t.setColor(0x99DCE4EE);c.drawText(subtitle,x+w/2,y+91,t);
  }
 }
 private void bottom(Canvas c){int[] x={682,800,918};for(int i=0;i<3;i++){glass(c,x[i]-39,783,x[i]+39,861,40);t.setTextAlign(Paint.Align.CENTER);t.setTextSize(42);t.setColor(Color.WHITE);t.setTypeface(Typeface.create("sans-serif",0));if(i==0)book(c,x[i],822,.62f);else if(i==1){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(x[i],821,15,p);c.drawCircle(x[i],821,5,p);p.setStyle(Paint.Style.FILL);}else{c.drawCircle(x[i],811,9,p);p.setColor(Color.WHITE);c.drawOval(x[i]-15,821,x[i]+15,846,p);}}}
 private void glass(Canvas c,float l,float top,float r,float b,float rad){p.setShader(new LinearGradient(l,top,r,b,new int[]{0xB8323D57,0x77404B67,0x55303B54,0x66333D55},new float[]{0f,.34f,.72f,1f},Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);p.setShadowLayer(28,0,10,0x77030A18);c.drawRoundRect(l,top,r,b,rad,rad,p);p.clearShadowLayer();p.setShader(null);p.setShader(new LinearGradient(l,top,l,b,0x33FFFFFF,0x00333B55,Shader.TileMode.CLAMP));c.drawRoundRect(l+2,top+2,r-2,b-2,rad-2,rad-2,p);p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.1f);p.setColor(0x99F4F5FF);p.setShadowLayer(9,0,0,0x66DCE8FF);c.drawRoundRect(l,top,r,b,rad,rad,p);p.clearShadowLayer();p.setStrokeWidth(1);p.setColor(0x66FFFFFF);c.drawRoundRect(l+4,top+4,r-4,b-4,rad-4,rad-4,p);p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(l,top,l,b,0x44FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));c.drawRoundRect(l+rad,top+2,r-rad,top+8,4,4,p);p.setShader(null);p.setShader(new LinearGradient(l,top,l,b,0x00FFFFFF,0x18E9BD72,Shader.TileMode.CLAMP));c.drawRoundRect(l+8,b-8,r-8,b-2,rad,rad,p);p.setShader(null);}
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