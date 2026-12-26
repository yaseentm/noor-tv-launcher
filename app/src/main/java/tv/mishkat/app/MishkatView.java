package tv.mishkat.app;
import android.content.Context;import android.graphics.*;import android.view.*;import java.text.SimpleDateFormat;import java.util.*;
public final class MishkatView extends View {
 interface Listener{void play();void previous();void next();void chooseSurah();void chooseReciter();void settings();}
 private Listener listener;private final Paint p=new Paint(3),t=new Paint(3);private Typeface amiri,plex;private int scene=0;private float parallax=0;private String city="إسطنبول",temp="--°",weather="الطقس المحلي",hijri="التاريخ الهجري",surah="سورة الملك",reciter="عبد الباسط عبد الصمد",status="";
 private String[] prayer={"01:06 PM","03:24 PM","05:42 PM","07:02 PM","05:51 AM"},verse={"تَبَارَكَ","الَّذِي","بِيَدِهِ","الْمُلْكُ"};private int active=-1;private boolean playing=false;
 public MishkatView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);setFocusable(true);try{amiri=Typeface.createFromAsset(c.getAssets(),"fonts/Amiri-Regular.ttf");plex=Typeface.createFromAsset(c.getAssets(),"fonts/IBMPlexSansArabic-Regular.ttf");}catch(Exception ignored){amiri=Typeface.create("serif",0);plex=Typeface.create("sans-serif",0);}}
 void setListener(Listener l){listener=l;}void setParallax(float x){parallax=x;invalidate();}void setCity(String s){city=s;invalidate();}void setHijriDate(String s){hijri=s;invalidate();}void setWeather(String a,String b){temp=a;weather=b;invalidate();}
 void setReciterName(String s){reciter=s;invalidate();}void setStatus(String s){status=s;invalidate();}
 void setPrayerTimes(String[] a){if(a!=null&&a.length>=5)for(int i=0;i<5;i++)prayer[i]=fmt(a[i]);invalidate();}
 private String fmt(String s){try{String[] a=s.split(":");int h=Integer.parseInt(a[0]),m=Integer.parseInt(a[1]);return String.format(Locale.US,"%d:%02d %s",h%12==0?12:h%12,m,h>=12?"PM":"AM");}catch(Exception e){return s;}}
 void setRecitation(String s,String q,String v,String[] w,int a,boolean pl){surah=s;reciter=q;status=v;verse=w==null||w.length==0?new String[]{"بانتظار التلاوة"}:w;active=a;playing=pl;invalidate();}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/1600f,getHeight()/900f);scene(c);clock(c);foreground(c);top(c);player(c);dua(c);prayers(c);bottom(c);c.restore();postInvalidateDelayed(500);}
 private void scene(Canvas c){
  int sky=scene==0?0xFF303D5B:scene==1?0xFF0B1935:0xFF405E66,glow=scene==0?0xFFF1A36D:scene==1?0xFF354D78:0xFFE6B57C;
  p.setShader(new LinearGradient(0,0,0,900,sky,glow,Shader.TileMode.CLAMP));c.drawRect(0,0,1600,900,p);p.setShader(null);
  p.setShader(new RadialGradient(1260,scene==1?170:390,380,new int[]{0x99FFE8B4,0x33F3A45C,0x00F3A45C},null,Shader.TileMode.CLAMP));c.drawCircle(1260,390,380,p);p.setShader(null);
  p.setColor(scene==1?0xFFE4E9F4:0xFFFFD18A);c.drawCircle(1260,scene==1?180:390,scene==1?48:54,p);
  p.setColor(scene==2?0x4488D5B0:0x55FFFFFF);for(int i=0;i<6;i++){float x=70+i*260,y=300+(i%3)*35;c.drawOval(x,y,x+210,y+24,p);c.drawOval(x+40,y-18,x+170,y+24,p);}\n  if(scene==1){p.setColor(0xCCFFFFFF);for(int i=0;i<44;i++){float x=(i*137)%1580+8,y=(i*71)%280+24;c.drawCircle(x,y,(i%4==0)?2.4f:1.2f,p);}}
  Path far=new Path();far.moveTo(0,550);far.lineTo(180,390);far.lineTo(330,455);far.lineTo(520,310);far.lineTo(720,440);far.lineTo(930,290);far.lineTo(1130,420);far.lineTo(1320,320);far.lineTo(1600,485);far.lineTo(1600,900);far.lineTo(0,900);far.close();
  p.setShader(new LinearGradient(0,300,0,760,0xFF53617A,0xFF1A2A40,Shader.TileMode.CLAMP));c.drawPath(far,p);p.setShader(null);
  p.setShader(new LinearGradient(0,590,0,900,0xCC344458,0xFF101F30,Shader.TileMode.CLAMP));c.drawRect(0,590,1600,900,p);p.setShader(null);
  p.setColor(0x44FFD99A);for(int i=0;i<22;i++){float y=635+i*11,w=80+(i%5)*37;c.drawRect(1100-w/2,y,1100+w/2,y+2,p);}
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0xDD111B2A);for(int i=0;i<3;i++){float x=1370+i*52,y=240+(i%2)*22;c.drawArc(x,y,x+25,y+14,200,140,false,p);c.drawArc(x+25,y,x+50,y+14,200,140,false,p);}p.setStyle(Paint.Style.FILL);
 }
 private void clock(Canvas c){String time=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());t.setTypeface(Typeface.create("sans-serif-thin",0));t.setTextSize(252);t.setTextAlign(Paint.Align.CENTER);t.setColor(0x66FFFFFF);t.setStyle(Paint.Style.FILL);t.setShadowLayer(18,0,4,0x55FFFFFF);c.drawText(time,800,330,t);t.clearShadowLayer();t.setStyle(Paint.Style.STROKE);t.setStrokeWidth(2);t.setColor(0x99FFFFFF);c.drawText(time,800,330,t);t.setStyle(Paint.Style.FILL);}
 private void foreground(Canvas c){
  c.save();c.translate(parallax,0);
  Path m=new Path();m.moveTo(0,535);m.lineTo(140,470);m.lineTo(260,415);m.lineTo(390,390);m.lineTo(520,300);m.lineTo(650,250);m.lineTo(760,285);m.lineTo(890,355);m.lineTo(1040,390);m.lineTo(1190,365);m.lineTo(1320,420);m.lineTo(1460,485);m.lineTo(1600,520);m.lineTo(1600,900);m.lineTo(0,900);m.close();
  p.setShader(new LinearGradient(0,250,0,900,0xFF101A2A,0xFF07121F,Shader.TileMode.CLAMP));c.drawPath(m,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);p.setColor(0x77D7E4F1);Path snow=new Path();snow.moveTo(390,390);snow.lineTo(520,300);snow.lineTo(650,250);snow.lineTo(760,285);snow.lineTo(890,355);snow.lineTo(1040,390);snow.lineTo(1190,365);c.drawPath(snow,p);p.setStyle(Paint.Style.FILL);
  p.setColor(0xFF111A25);c.drawRoundRect(86,454,166,566,12,12,p);p.setColor(0xFFFFC56D);c.drawRoundRect(99,470,153,548,5,5,p);p.setShader(new RadialGradient(126,510,60,0x99FFD38A,0x00FFD38A,Shader.TileMode.CLAMP));c.drawCircle(126,510,60,p);p.setShader(null);
  if(scene==2){p.setColor(0xFF091C1D);for(int i=0;i<7;i++){float x=1180+i*62;Path tree=new Path();tree.moveTo(x,610);tree.lineTo(x+25,505-(i%3)*18);tree.lineTo(x+50,610);tree.close();c.drawPath(tree,p);c.drawRect(x+22,600,x+28,680,p);}}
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
 private void prayers(Canvas c){String[] n={"الظهر","العصر","المغرب"};int[] x={288,610,1044},w={284,394,284},ix={0,1,2};for(int i=0;i<3;i++){glass(c,x[i],628,x[i]+w[i],754,40);if(i==1){p.setColor(0x66E9BD72);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawRoundRect(x[i],628,x[i]+w[i],754,40,40,p);p.setStyle(Paint.Style.FILL);}t.setTextAlign(Paint.Align.CENTER);t.setTypeface(Typeface.create(amiri,Typeface.BOLD));t.setTextSize(29);t.setColor(i==1?0xFFFFD37E:Color.WHITE);c.drawText(n[i],x[i]+w[i]/2,672,t);t.setTypeface(plex);t.setTextSize(28);c.drawText(prayer[ix[i]],x[i]+w[i]/2,715,t);t.setTextSize(43);c.drawText(i==2?"☾":"۞",x[i]+45,711,t);}}
 private void bottom(Canvas c){int[] x={682,800,918};for(int i=0;i<3;i++){glass(c,x[i]-39,783,x[i]+39,861,40);t.setTextAlign(Paint.Align.CENTER);t.setTextSize(42);t.setColor(Color.WHITE);t.setTypeface(Typeface.create("sans-serif",0));if(i==0)book(c,x[i],822,.62f);else if(i==1){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(x[i],821,15,p);c.drawCircle(x[i],821,5,p);p.setStyle(Paint.Style.FILL);}else{c.drawCircle(x[i],811,9,p);p.setColor(Color.WHITE);c.drawOval(x[i]-15,821,x[i]+15,846,p);}}}
 private void glass(Canvas c,float l,float top,float r,float b,float rad){p.setShader(new LinearGradient(l,top,r,b,0x88424B63,0x55404B61,Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);p.setShadowLayer(22,0,9,0x55000000);c.drawRoundRect(l,top,r,b,rad,rad,p);p.clearShadowLayer();p.setShader(null);p.setColor(0x77FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);c.drawRoundRect(l,top,r,b,rad,rad,p);p.setStyle(Paint.Style.FILL);p.setColor(0x44FFFFFF);c.drawLine(l+rad,top+2,r-rad,top+2,p);}
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_UP)return true;float x=e.getX()*1600/getWidth(),y=e.getY()*900/getHeight();if(y>780&&x>640&&x<760){if(listener!=null)listener.chooseSurah();}else if(y>780&&x>=760&&x<875){scene=(scene+1)%3;invalidate();}else if(y>780&&x>=875&&x<1000){if(listener!=null)listener.chooseReciter();}else if(y>395&&y<555&&x>1145){if(x<1230){if(listener!=null)listener.previous();}else if(x<1320){if(listener!=null)listener.play();}else if(listener!=null)listener.next();}else if(y<150&&x<400){scene=(scene+1)%3;invalidate();}else if(y>625&&y<760&&listener!=null)listener.settings();performClick();return true;}
 @Override public boolean performClick(){super.performClick();return true;}
}