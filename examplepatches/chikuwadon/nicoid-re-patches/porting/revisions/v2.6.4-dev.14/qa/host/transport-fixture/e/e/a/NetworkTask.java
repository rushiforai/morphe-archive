package e.e.a;
public class NetworkTask {
 public java.net.HttpURLConnection current;public boolean cancelled;public int binds,releases;
 public boolean bind(java.net.HttpURLConnection c){if(cancelled)return false;current=c;binds++;return true;}
 public void release(java.net.HttpURLConnection c){if(current!=c)throw new AssertionError("release ownership");current=null;releases++;}
 public boolean cancelled(){return cancelled;}
}
