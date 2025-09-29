import processing.data.*;
import processing.core.*;

public class Notification{

  String notificationText;
  int arrivalTime = 0;
  
  public Notification(JSONObject data, int arrivalTime){
    String method = data.getString("method");
    method = method.substring("miencraft:".length());
    switch(method){
      case "notification/server/started":
        notificationText = "Server started";
        break;
      case "notification/server/stopping":
        notificationText = "Server shutting down";
        break;
      case "notification/server/saving":
        notificationText = "Server save started";
        break;
      case "notification/server/saved":
        notificationText = "Server save completed";
        break;
      case "notification/players/joined":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject player = params.getJSONObject(0);
          notificationText = player.getString("name")+" joined the game";
        }
        break;
      case "notification/players/left":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject player = params.getJSONObject(0);
          notificationText = player.getString("name")+" left the game";
        }
        break;
      case "notification/operators/added":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject opperator = params.getJSONObject(0);
          JSONObject player = opperator.getJSONObject("player");
          notificationText = "Opped "+player.getString("name")+" at level "+opperator.getInt("permissionLevel")+" and "+(opperator.getBoolean("bypassesPlayerLimit")?"can":"can't")+" bypass player limit";
        }
        break;
      case "notification/operators/removed":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject opperator = params.getJSONObject(0);
          JSONObject player = opperator.getJSONObject("player");
          notificationText = "Deopped "+player.getString("name");
        }
        break;
      case "notification/allowlist/added":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject player = params.getJSONObject(0);
          notificationText = player.getString("name")+" was added to the whitelist";
        }
        break;
      case "notification/allowlist/removed":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject player = params.getJSONObject(0);
          notificationText = player.getString("name")+" was removed from the whitelist";
        }
        break;
      case "notification/ip_bans/added":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject ipban = params.getJSONObject(0);
          notificationText = "Banned ip "+ipban.getString("ip")+" "+(!ipban.isNull("reason")?"for "+ipban.getString("reason "):"")+"by "+ipban.getString("source");
        }
        break;
      case "notification/ip_bans/removed":
        if(true){
          JSONArray params = data.getJSONArray("params");
          notificationText = "Unbanned ip "+params.get(0);
        }
        break;
      case "notification/bans/added":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject ban = params.getJSONObject(0);
          JSONObject player = ban.getJSONObject("player");
          notificationText = "Banned "+player.getString("name")+" "+(!ban.isNull("reason")?"for "+ban.getString("reason "):"")+"by "+ban.getString("source");
        }
        break;
      case "notification/bans/removed":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject player = params.getJSONObject(0);
          notificationText = "Unbanned "+player.getString("name");
        }
        break;
      case "notification/gamerules/updated":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject gamerule = params.getJSONObject(0);
          notificationText = "Updated game rule "+gamerule.getString("key")+" to "+gamerule.getString("value");
        }
        break;
      case "notification/server/status":
        if(true){
          JSONArray params = data.getJSONArray("params");
          JSONObject state = params.getJSONObject(0);
          int numPlayers = state.getJSONArray("players").size();
          String version = state.getJSONObject("version").getString("name");
          notificationText = "Server status: "+(state.getBoolean("started")? "Started with "+numPlayers+"players online":"Not started")+" verion: "+version;
        }
        break;
     default:
       notificationText = method;
    }
    
    System.out.println(data);
    this.arrivalTime = arrivalTime;
  }
  
  void draw(int notificaionNumber, PGraphics render){
    render.fill(0);
    render.textSize(20);
    float textLength = render.textWidth(notificationText);
    
    render.rect(1280 - textLength - 30, 720 - (30*notificaionNumber)-35,textLength+ 20,25);
    render.fill(255);
    render.textAlign(PConstants.RIGHT,PConstants.TOP);
    render.text(notificationText, 1280 - 20, 720 - (30*notificaionNumber)-30);
  }
  
  
  boolean tooOld(int currentTime){
    if(currentTime - arrivalTime >25000){
      return true;
    } else {
      return false;
    }
  }

}
