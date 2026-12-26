package tv.mishkat.app;
import android.app.*;import android.os.*;import android.view.*;import android.hardware.*;import android.view.WindowManager;import android.widget.*;import android.text.InputType;import org.json.JSONObject;import java.net.URLEncoder;import java.util.concurrent.*;
public class MainActivity extends Activity implements QuranPlayer.Listener, SensorEventListener {
 private MishkatView home;private QuranPlayer player;private SensorManager sensors;private Sensor accelerometer;private final ExecutorService io=Executors.newSingleThreadExecutor();
 private String city="إسطنبول",cityApi="Istanbul";private int cityIndex=0;
 private final String[] names={"عبد الباسط عبد الصمد","مشاري العفاسي","محمود خليل الحصري","محمد صديق المنشاوي","محمد الطبلاوي","عبد الرحمن السديس","سعود الشريم","ماهر المعيقلي","ياسر الدوسري"};
 private final String[] cities={"إسطنبول","غازي عنتاب","أضنة","أنقرة","حلب","الموصل"},codes={"Istanbul","Gaziantep","Adana","Ankara","Aleppo","Mosul"},countries={"Turkey","Turkey","Turkey","Turkey","Syria","Iraq"};
 private final double[][] coords={{41.0082,28.9784},{37.0662,37.3833},{36.9914,35.3308},{39.9334,32.8597},{36.2021,37.1343},{36.34,43.13}};
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512|4096);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  home=new MishkatView(this);setContentView(home);player=new QuranPlayer(this,this);sensors=(SensorManager)getSystemService(SENSOR_SERVICE);if(sensors!=null)accelerometer=sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
  home.setListener(new MishkatView.Listener(){public void play(){if(player.isPrepared())player.toggle();else player.play(67);}public void previous(){player.play(Math.max(1,player.getSurah()-1));}public void next(){player.play(Math.min(114,player.getSurah()+1));}public void chooseSurah(){surahDialog();}public void chooseReciter(){reciterDialog();}public void settings(){settingsDialog();}});
  home.setCity(city);refreshPrayer();refreshWeather();player.setReciter(names[0]);player.play(67);
 }
 private void settingsDialog(){
  final String[] items={"الموقع والطقس","اختيار القارئ","اختيار السورة","تحديث مواقيت الصلاة والطقس","تغيير المشهد"};
  new AlertDialog.Builder(this).setTitle("إعدادات سكون").setItems(items,(d,w)->{
   if(w==0)cityDialog();
   else if(w==1)reciterDialog();
   else if(w==2)surahDialog();
   else if(w==3){refreshPrayer();refreshWeather();Toast.makeText(this,"جارٍ تحديث البيانات",Toast.LENGTH_SHORT).show();}
   else if(w==4)home.cycleScene();
  }).setNegativeButton("إغلاق",null).show();
 }
 private void reciterDialog(){new AlertDialog.Builder(this).setTitle("اختر القارئ").setItems(names,(d,w)->{home.setReciterName(names[w]);player.setReciter(names[w]);player.play(player.getSurah());}).show();}
 private void surahDialog(){EditText e=new EditText(this);e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setHint("1 - 114");new AlertDialog.Builder(this).setTitle("اختر السورة").setView(e).setPositiveButton("تشغيل",(d,w)->{try{int n=Integer.parseInt(e.getText().toString());if(n>0&&n<115)player.play(n);}catch(Exception ignored){}}).setNegativeButton("إلغاء",null).show();}
 private void cityDialog(){new AlertDialog.Builder(this).setTitle("اختر المدينة").setItems(cities,(d,w)->{cityIndex=w;city=cities[w];cityApi=codes[w];home.setCity(city);refreshPrayer();refreshWeather();}).show();}
 private void refreshPrayer(){io.execute(()->{try{String u="https://api.aladhan.com/v1/timingsByCity?city="+URLEncoder.encode(cityApi,"UTF-8")+"&country="+URLEncoder.encode(countries[cityIndex],"UTF-8")+"&method=13";JSONObject data=Api.get(u).getJSONObject("data");JSONObject t=data.getJSONObject("timings");String[] a={t.getString("Dhuhr"),t.getString("Asr"),t.getString("Maghrib"),t.getString("Isha"),t.getString("Fajr")};String hijri=data.getJSONObject("date").getJSONObject("hijri").getString("date");runOnUiThread(()->{home.setPrayerTimes(a);home.setHijriDate(hijri);});}catch(Exception ignored){}});}
 private void refreshWeather(){io.execute(()->{try{double[] p=coords[cityIndex];String u="https://api.open-meteo.com/v1/forecast?latitude="+p[0]+"&longitude="+p[1]+"&current=temperature_2m,weather_code&timezone=auto";JSONObject cur=Api.get(u).getJSONObject("current");String temp=Math.round(cur.getDouble("temperature_2m"))+"°";int code=cur.getInt("weather_code");String desc=code==0?"سماء صافية":code<4?"غائم جزئياً":code<70?"أجواء غائمة":"احتمال هطول";runOnUiThread(()->home.setWeather(temp,desc));}catch(Exception ignored){}});}
 @Override public void onProgress(String s,String q,String v,String[] w,int active,boolean playing){runOnUiThread(()->home.setRecitation(s,q,v,w,active,playing));}
 @Override public void onError(String m){runOnUiThread(()->home.setStatus(m));}
 @Override protected void onResume(){super.onResume();if(sensors!=null&&accelerometer!=null)sensors.registerListener(this,accelerometer,SensorManager.SENSOR_DELAY_GAME);}
 @Override protected void onPause(){if(sensors!=null)sensors.unregisterListener(this);super.onPause();}
 @Override public void onSensorChanged(SensorEvent e){if(home!=null&&e.sensor.getType()==Sensor.TYPE_ACCELEROMETER)home.setParallax(Math.max(-22,Math.min(22,e.values[0]*2.8f)),Math.max(-10,Math.min(10,e.values[1]*1.4f)));}
 @Override public void onAccuracyChanged(Sensor s,int a){}
 @Override protected void onDestroy(){if(player!=null)player.release();io.shutdownNow();super.onDestroy();}
}