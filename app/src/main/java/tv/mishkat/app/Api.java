package tv.mishkat.app;
import org.json.JSONObject;import java.io.*;import java.net.*;
final class Api {
 static JSONObject get(String address)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(address).openConnection();c.setRequestMethod("GET");c.setConnectTimeout(12000);c.setReadTimeout(18000);c.setRequestProperty("Accept","application/json");
  try{int code=c.getResponseCode();if(code<200||code>=300)throw new Exception("HTTP "+code);BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"));StringBuilder b=new StringBuilder();String s;while((s=r.readLine())!=null)b.append(s);r.close();return new JSONObject(b.toString());}finally{c.disconnect();}
 }
 private Api(){}
}