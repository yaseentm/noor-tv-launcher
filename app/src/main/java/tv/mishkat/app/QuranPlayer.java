package tv.mishkat.app;
import android.content.Context;import android.media.*;import android.os.*;import org.json.*;import java.net.URLEncoder;import java.util.*;import java.util.concurrent.*;
final class QuranPlayer {
 interface Listener{void onProgress(String surah,String reciter,String verse,String[] words,int active,boolean playing);void onError(String message);}
 private static final String API="https://api.mp3quran.net/v4";private final Listener listener;private final ExecutorService io=Executors.newSingleThreadExecutor();private final Handler h=new Handler(Looper.getMainLooper());
 private MediaPlayer media;private String reciter="عبد الباسط عبد الصمد",code=null;private int surah=67;private boolean prepared=false;private Runnable ticker;private final List<Word> words=new ArrayList<>();
 private static class Word{int ayah,pos,start,end;String text;Word(int a,int p,int s,int e,String t){ayah=a;pos=p;start=s;end=e;text=t;}}
 QuranPlayer(Context c,Listener l){listener=l;}int getSurah(){return surah;}boolean isPrepared(){return prepared&&media!=null;}void setReciter(String n){reciter=n;code=null;}
 void play(int n){surah=Math.max(1,Math.min(114,n));prepared=false;if(media!=null){try{media.stop();}catch(Exception ignored){}media.release();media=null;}words.clear();emit("جارٍ تجهيز التلاوة…",new String[0],-1,false);io.execute(this::load);}
 private void load(){try{
  JSONObject audioData=null,timing=null;
  if(code==null){
   JSONObject search=Api.get(API+"/reciters?q="+URLEncoder.encode(reciter,"UTF-8"));
   JSONArray found=search.getJSONArray("data");if(found.length()==0)throw new Exception("لم يتم العثور على القارئ");
   String rc=found.getJSONObject(0).getString("code");
   JSONArray recs=Api.get(API+"/recitations?reciter="+URLEncoder.encode(rc,"UTF-8")+"&all=true").getJSONArray("data");
   for(int i=0;i<recs.length();i++){
    String candidate=recs.getJSONObject(i).getString("code");
    try{
     String base=API+"/recitations/"+candidate+"/surahs/"+surah;
     JSONObject ad=Api.get(base).getJSONObject("data");
     JSONObject td=Api.get(base+"/word-timings?include=text&all=true").getJSONObject("data");
     JSONArray segments=td.optJSONArray("words");
     if(segments!=null&&segments.length()>0){code=candidate;audioData=ad;timing=td;break;}
    }catch(Exception ignored){}
   }
   if(audioData==null||timing==null)throw new Exception("لا تتوفر تلاوة متزامنة بالكلمات لهذا القارئ أو لهذه السورة");
  }else{
   String base=API+"/recitations/"+code+"/surahs/"+surah;
   audioData=Api.get(base).getJSONObject("data");
   timing=Api.get(base+"/word-timings?include=text&all=true").getJSONObject("data");
  }
  String audio=audioData.getJSONObject("files").getJSONObject("original").getString("url");
  JSONArray seg=timing.optJSONArray("words");HashMap<String,String> map=new HashMap<>();
  JSONObject tx=timing.optJSONObject("text");if(tx!=null){JSONArray ay=tx.optJSONArray("ayahs");if(ay!=null)for(int i=0;i<ay.length();i++){JSONArray row=ay.optJSONArray(i);if(row==null||row.length()<2)continue;int no=row.optInt(0);JSONArray ww=row.optJSONArray(1);if(ww!=null)for(int j=0;j<ww.length();j++){JSONArray pair=ww.optJSONArray(j);if(pair!=null&&pair.length()>1)map.put(no+":"+pair.optInt(0),pair.optString(1));}}}
  if(seg==null||seg.length()==0)throw new Exception("لا توجد بيانات توقيت للكلمات في هذه التلاوة");
  synchronized(words){words.clear();for(int i=0;i<seg.length();i++){JSONArray a=seg.optJSONArray(i);if(a==null||a.length()<4)continue;int ay=a.optInt(0),pos=a.optInt(1);String key=ay+":"+pos;words.add(new Word(ay,pos,a.optInt(2),a.optInt(3),map.containsKey(key)?map.get(key):""));}}
  MediaPlayer mp=new MediaPlayer();mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());mp.setDataSource(audio);mp.setOnPreparedListener(p->{media=p;prepared=true;p.start();startTicker();});mp.setOnErrorListener((p,w,e)->{listener.onError("تعذر تشغيل التلاوة");return true;});mp.prepareAsync();
 }catch(Exception e){String m=e.getMessage()==null?"تعذر تحميل التلاوة":e.getMessage();h.post(()->listener.onError(m));}}
 void toggle(){if(media==null||!prepared)return;if(media.isPlaying())media.pause();else media.start();update();}
 private void startTicker(){if(ticker!=null)h.removeCallbacks(ticker);ticker=new Runnable(){public void run(){update();if(media!=null&&media.isPlaying())h.postDelayed(this,60);}};h.post(ticker);}
 private void update(){if(media==null||!prepared)return;int t=media.getCurrentPosition(),active=-1,ay=1;List<Word> cp; synchronized(words){cp=new ArrayList<>(words);}for(int i=0;i<cp.size();i++){Word w=cp.get(i);if(w.start<=t&&t<w.end){active=i;ay=w.ayah;break;}}
  ArrayList<String> line=new ArrayList<>();int index=0;for(int i=0;i<cp.size();i++){Word w=cp.get(i);if(w.ayah==ay&&w.text.length()>0){if(i==active)index=line.size();line.add(w.text);}}
  emit("سورة "+surahName(surah),line.toArray(new String[0]),active<0?-1:index,media.isPlaying());}
 private void emit(String v,String[] w,int a,boolean p){h.post(()->listener.onProgress(surahName(surah),reciter,v,w,a,p));}
 private String surahName(int n){String[] a={"الفاتحة","البقرة","آل عمران","النساء","المائدة","الأنعام","الأعراف","الأنفال","التوبة","يونس","هود","يوسف","الرعد","إبراهيم","الحجر","النحل","الإسراء","الكهف","مريم","طه","الأنبياء","الحج","المؤمنون","النور","الفرقان","الشعراء","النمل","القصص","العنكبوت","الروم","لقمان","السجدة","الأحزاب","سبأ","فاطر","يس","الصافات","ص","الزمر","غافر","فصلت","الشورى","الزخرف","الدخان","الجاثية","الأحقاف","محمد","الفتح","الحجرات","ق","الذاريات","الطور","النجم","القمر","الرحمن","الواقعة","الحديد","المجادلة","الحشر","الممتحنة","الصف","الجمعة","المنافقون","التغابن","الطلاق","التحريم","الملك","القلم","الحاقة","المعارج","نوح","الجن","المزمل","المدثر","القيامة","الإنسان","المرسلات","النبأ","النازعات","عبس","التكوير","الانفطار","المطففين","الانشقاق","البروج","الطارق","الأعلى","الغاشية","الفجر","البلد","الشمس","الليل","الضحى","الشرح","التين","العلق","القدر","البينة","الزلزلة","العاديات","القارعة","التكاثر","العصر","الهمزة","الفيل","قريش","الماعون","الكوثر","الكافرون","النصر","المسد","الإخلاص","الفلق","الناس"};return n>0&&n<=114?a[n-1]:"القرآن الكريم";}
 void release(){if(ticker!=null)h.removeCallbacks(ticker);if(media!=null){media.release();media=null;}io.shutdownNow();}
}