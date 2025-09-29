import java.net.http.WebSocket;
import java.net.http.HttpClient;
import java.net.URI;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CompletableFuture;
import java.nio.ByteBuffer;
import processing.data.JSONObject;
import processing.core.PApplet;
import java.io.StringReader;
import javax.net.ssl.SSLContext;

public class WebSocketConnection{
  
  private boolean connected = false;
  
  private WebSocket ws;
  
  private StringBuilder incommingDataBuffer = new StringBuilder();
  
  private DataCallback callBack;
  
  public WebSocketConnection(String ipAddress, int port, String authToken, boolean useTLS, DataCallback callback){
    WebSocket.Builder webSocketBuilder = HttpClient.newHttpClient().newWebSocketBuilder();
    webSocketBuilder.header("Authorization","Bearer "+ authToken);
    this.callBack = callback;
    try{
      CompletableFuture<WebSocket> cfs = webSocketBuilder.buildAsync(new URI((useTLS ? "wss://": "ws://") + ipAddress+":"+port), new HandleWSocket());
      ws = cfs.get();
    }catch(Exception e){
      throw new RuntimeException("Exeception while building web socket",e);
    }
    
  }
  
  public WebSocketConnection(String ipAddress, int port, String authToken, boolean useTLS, DataCallback callback, SSLContext sslContext){
    HttpClient httpClient = HttpClient.newBuilder().sslContext(sslContext).build();
    WebSocket.Builder webSocketBuilder = httpClient.newWebSocketBuilder();
    webSocketBuilder.header("Authorization","Bearer "+ authToken);
    this.callBack = callback;
    try{
      CompletableFuture<WebSocket> cfs = webSocketBuilder.buildAsync(new URI((useTLS ? "wss://": "ws://") + ipAddress+":"+port), new HandleWSocket());
      ws = cfs.get();
    }catch(Exception e){
      throw new RuntimeException("Exeception while building web socket",e);
    }
    
  }
  
  public boolean isConnected(){
    return connected;
  }
  
  public void close(){
    ws.abort();
  }
  
  public void send(JSONObject data){
    if(connected){
      ws.sendText(data.toString(),true);
    } else {
      System.err.println("Attmepted to send data over a closed web socket");
    }
  }
  
  
  class HandleWSocket implements WebSocket.Listener{
    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last){
      //where actual data we care about is recieved
      incommingDataBuffer.append(data.toString());
      
      if(last){
        String output = incommingDataBuffer.toString();
        JSONObject json = new JSONObject(new StringReader(output));
        //call this back to the main program here
        callBack.onData(json);
        incommingDataBuffer = new StringBuilder();
      }
            
      webSocket.request(1);
      return null;
    }
    
    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
      System.out.println("CLOSED! "+statusCode+" "+reason);
      connected = false;
      return null;
    }
    
    @Override
    public void onOpen(WebSocket webSocket){
      connected = true;
      webSocket.request(1);
      //webSocket.sendText("{\"method\": \"rpc.discover\", \"id\": -69}\n",true);
    }
    
    @Override
    public void onError(WebSocket webSocket, Throwable error){
      System.err.println("Web socket ERROR!! ");
      error.printStackTrace();
    }
  }
  
  public interface DataCallback{
    void onData(JSONObject data);
  }
}
