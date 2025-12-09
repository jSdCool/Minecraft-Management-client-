import java.security.*;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;
import java.io.CharArrayWriter;
void setup(){
  size(1280,720, P3D);
  textSize(50);
  ui = new UiFrame(this,1280,720);
  
  startEnterIp = new UiTextBox(ui, 100, 200, 600, 50);
  startEnterPort = new UiTextBox(ui, 100, 300, 600, 50);
  startEnterToken = new UiTextBox(ui, 100, 400, 600, 50);
  
  startEnterPort.setAllowList("1234567890");
  
  startEnterIp.setPlaceHolder("Server address");
  startEnterPort.setPlaceHolder("Management server port");
  startEnterToken.setPlaceHolder("Server secret");
  
  storedCredentials = loadJSONObject("creds.json");
  if(storedCredentials != null){
    startEnterIp.setContence(storedCredentials.getString("ip"));
    startEnterPort.setContence(storedCredentials.getInt("port")+"");
    startEnterToken.setContence(storedCredentials.getString("token"));
    if(!storedCredentials.isNull("useTLS")){
      allowAllCerts = storedCredentials.getBoolean("allow_all_certs");
      useTLS = storedCredentials.getBoolean("useTLS");
    }
  }
  
  
  startIpText = new UiText(ui, "Server Address:",100,175,40, LEFT, CENTER);
  startPortText = new UiText(ui, "Port:",100,275,40,LEFT, CENTER);
  startTokenText = new UiText(ui, "Secret:",100,375,40,LEFT, CENTER);
  useTLSText = new UiText(ui, "Use TLS",160,585,40,LEFT, CENTER);
  allowAllCertsText = new UiText(ui, "Allow self signed certs",160,645,40,LEFT, CENTER);
  
  connectButton = new UiButton(ui, 100,500,600,50,"Connect" ,255, #D541DE);
  
  useTLSButton = new UiButton(ui, 100,560,50,50,255, 0);
  allowAllCertsButton = new UiButton(ui, 100,620,50,50, 255, 0);
  
  sendButton = new UiButton(ui,15,10,100,20, "Send",255,0);
  
  //
  
  //socket.send(DISCOVER_COMMAND);
  hint(ENABLE_KEY_REPEAT);
}

WebSocketConnection socket;

final int DISCOVER_COMMAND_ID = -666;
final int OUTPUT_TEXT_SIZE = 25;
final JSONObject DISCOVER_COMMAND = parseJSONObject("{\"method\": \"rpc.discover\", \"id\": "+DISCOVER_COMMAND_ID+"}");

JSONObject discovery, storedCredentials;

ArrayList<ServerMethod> serverMethods = new ArrayList<>();
ArrayList<Notification> notifications = new ArrayList<>();
ArrayList<String> resultText = new ArrayList<>();
HashMap<Integer,String> methodIdMap = new HashMap<>();
ServerMethod workingCommand = null;

enum Menu {
  START_SCREEN,
  CONNECTING,
  MANAGE
}
Menu currentMenu = Menu.START_SCREEN;

UiFrame ui;
UiTextBox startEnterIp,startEnterPort,startEnterToken;
UiText startIpText, startPortText, startTokenText, useTLSText, allowAllCertsText;
UiButton connectButton, sendButton, useTLSButton, allowAllCertsButton;

boolean discoveryReaddy = false;
boolean useTLS = true;
boolean allowAllCerts = false;
int scrollValue = 0;
int nextMessageId = 0;
String errorText = "";

void draw(){
  background(200);
  if(currentMenu == Menu.START_SCREEN){
    startEnterIp.draw();
    startEnterPort.draw();
    startEnterToken.draw();
    fill(0);
    startIpText.draw();
    startPortText.draw();
    startTokenText.draw();
    connectButton.draw();
    useTLSButton.draw();
    allowAllCertsButton.draw();
    useTLSText.draw();
    allowAllCertsText.draw();
    
    stroke(255,0,0);
    strokeWeight(5);
    if(useTLS){
      line(useTLSButton.x,useTLSButton.y+useTLSButton.lengthY/2,useTLSButton.x+useTLSButton.lengthX/2,useTLSButton.y+useTLSButton.lengthY);
      line(useTLSButton.x+useTLSButton.lengthX,useTLSButton.y,useTLSButton.x+useTLSButton.lengthX/2,useTLSButton.y+useTLSButton.lengthY);
    }
    if(allowAllCerts){
      line(allowAllCertsButton.x,allowAllCertsButton.y+allowAllCertsButton.lengthY/2,allowAllCertsButton.x+allowAllCertsButton.lengthX/2,allowAllCertsButton.y+allowAllCertsButton.lengthY);
      line(allowAllCertsButton.x+allowAllCertsButton.lengthX,allowAllCertsButton.y,allowAllCertsButton.x+allowAllCertsButton.lengthX/2,allowAllCertsButton.y+allowAllCertsButton.lengthY);
    }
    
    fill(255,0,0);
    textSize(10);
    textAlign(LEFT,TOP);
    text(errorText,720,40);
  } else if(currentMenu == Menu.CONNECTING){
    fill(255,0,0);
    textSize(70);
    textAlign(CENTER,CENTER);
    text("CONNECTING...",width/2,height/2);
  } else if(currentMenu == Menu.MANAGE){
    camera(width/2.0, height/2.0-scrollValue, (height/2.0) / tan(PI*30.0 / 180.0), width/2.0, height/2.0-scrollValue, 0, 0, 1, 0);
    if(discoveryReaddy){
      for(ServerMethod sm: serverMethods){
        sm.draw();
      }
    }
    if(workingCommand != null){
      SchemaObject param = workingCommand.getParameterSchema();
      if(param != null){
        fill(#4882F5);
        textSize(SchemaObject.TEXT_SIZE*ui.scale());
        textAlign(LEFT,TOP);
        float textWidth = textWidth(workingCommand.getParamName()+":  ");
        strokeWeight(1);
        stroke(0);
        rect(15,40+45*serverMethods.size()-5,textWidth + param.getWidth() + 10, param.getHeight()+10);
        fill(0);
        text(workingCommand.getParamName()+":",15,40+45*serverMethods.size());
        param.draw();
      }
    }
    if(workingCommand !=null){
      sendButton.draw();
      textSize(20);
      textAlign(LEFT,TOP);
      fill(0);
      text(workingCommand.getName(),130,10+45*serverMethods.size());
    }
    
    float outputYPos = calculateNonResultHeight() + 30;
    fill(0);
    textAlign(LEFT, TOP);
    textSize(OUTPUT_TEXT_SIZE);
    for(String line : resultText){
      text(line,10,outputYPos);
      outputYPos += OUTPUT_TEXT_SIZE;
    }
    
    camera();
    //scroll bar
    fill(0,80);
    rect(width-20,0,20,height);
    fill(#5A5A5A);
    rect(width-20,-scrollValue/calculateMaxScrollValue()*(height-10),20,10);
    
    for(int i=0;i<notifications.size();i++){
      notifications.get(i).draw(i,g);
    }
    
    for(int i=0;i<notifications.size();i++){
      if(notifications.get(i).tooOld(millis())){
        notifications.remove(i);
        i--;
      }
    }
  }
}

void mouseClicked(){
  if(currentMenu == Menu.START_SCREEN){
    startEnterIp.mouseClicked();
    startEnterPort.mouseClicked();
    startEnterToken.mouseClicked();
    
    if(connectButton.isMouseOver()){
      currentMenu = Menu.CONNECTING;
      thread("connectToServer");
    }
    
    if(useTLSButton.isMouseOver()){
      useTLS = !useTLS;
    }
    
    if(allowAllCertsButton.isMouseOver()){
      allowAllCerts = !allowAllCerts;
    }
  } else if(currentMenu == Menu.CONNECTING){
    
  } else if(currentMenu == Menu.MANAGE){
    if(!socket.isConnected()){
      currentMenu = Menu.START_SCREEN;
    }
    
    if(mouseX > width-20 && mouseX <= width){
      float screenPercent = 1.0*mouseY/height;
      scrollValue = -(int)(calculateMaxScrollValue() *screenPercent);
      return;
    }
    
    mouseY -= scrollValue;
    if(discoveryReaddy){
      for(ServerMethod sm: serverMethods){
        if(sm.isMouseOver()){
          println(sm);
          workingCommand = sm;
          SchemaObject param = sm.getParameterSchema();
          if(param != null){
            textSize(SchemaObject.TEXT_SIZE*ui.scale());
            float textWidth = textWidth(sm.getParamName()+":  ");
            param.setLeft(15+textWidth);
            param.setTop(40+45*serverMethods.size());
          }
        }
      } 
    }
    if(workingCommand != null){
      SchemaObject param = workingCommand.getParameterSchema();
      if(param != null){
        param.mouseClicked();
      }
      
      if(sendButton.isMouseOver()){
        Object raw_params = null;
        if(param != null){
          raw_params = param.getJSON();
        }
        JSONObject payload = new JSONObject();
        payload.setString("method",workingCommand.getName());
        payload.setInt("id", nextMessageId);
        methodIdMap.put(nextMessageId, workingCommand.getName());
        nextMessageId ++;
        JSONArray params = new JSONArray();
        SchemaArray.jsonArrayAppendUnknown(params,raw_params);
        if(params.size() > 0){
          payload.setJSONArray("params",params);
        }
        
        socket.send(payload);
        //println(raw_params);
      }
    }
  }
}

void keyPressed(){
  if(currentMenu == Menu.START_SCREEN){
    startEnterIp.keyPressed();
    startEnterPort.keyPressed();
    startEnterToken.keyPressed();
  } else if(currentMenu == Menu.CONNECTING){
    
  } else if(currentMenu == Menu.MANAGE){
    if(workingCommand != null){
      SchemaObject param = workingCommand.getParameterSchema();
      if(param != null){
        param.keyPressed();
      }
    }
  }
}

void keyReleased(){
  if(currentMenu == Menu.START_SCREEN){
    startEnterIp.keyReleased();
    startEnterPort.keyReleased();
    startEnterToken.keyReleased();
  } else if(currentMenu == Menu.CONNECTING){
    
  } else if(currentMenu == Menu.MANAGE){
    if(workingCommand != null){
      SchemaObject param = workingCommand.getParameterSchema();
      if(param != null){
        param.keyReleased();
      }
    }
  }
}

void keyTyped(){
  if(currentMenu == Menu.START_SCREEN){
    startEnterIp.keyTyped();
    startEnterPort.keyTyped();
    startEnterToken.keyTyped();
  } else if(currentMenu == Menu.CONNECTING){
    
  } else if(currentMenu == Menu.MANAGE){
    if(workingCommand != null){
      SchemaObject param = workingCommand.getParameterSchema();
      if(param != null){
        param.keyTyped();
      }
    }
  }
}

void mouseDragged(){
  if(currentMenu == Menu.MANAGE){
    if(mouseX > width-20 && mouseX <= width){
      float screenPercent = 1.0*mouseY/height;
      scrollValue = -(int)(calculateMaxScrollValue() *screenPercent);
      return;
    }
  }
}

void connectToServer(){
  try{
    if(allowAllCerts){
      SSLContext context = setupSslVerificationBypass();
      socket = new WebSocketConnection(startEnterIp.getContence(),Integer.parseInt(startEnterPort.getContence()),startEnterToken.getContence(),useTLS, (data) -> processResponse(data), context);
    } else{
      socket = new WebSocketConnection(startEnterIp.getContence(),Integer.parseInt(startEnterPort.getContence()),startEnterToken.getContence(),useTLS, (data) -> processResponse(data));
    }
    
    socket.send(DISCOVER_COMMAND);
    
    currentMenu = Menu.MANAGE;
    storedCredentials = new JSONObject();
    storedCredentials.setString("ip",startEnterIp.getContence());
    storedCredentials.setInt("port",Integer.parseInt(startEnterPort.getContence()));
    storedCredentials.setString("token",startEnterToken.getContence());
    storedCredentials.setBoolean("allow_all_certs",allowAllCerts);
    storedCredentials.setBoolean("useTLS",useTLS);
    saveJSONObject(storedCredentials,"creds.json");
  } catch (Exception e){
    currentMenu = Menu.START_SCREEN;
    CharArrayWriter stackWriter = new CharArrayWriter();
    e.printStackTrace();
    e.printStackTrace(new PrintWriter(stackWriter));
    if(socket!= null && socket.isConnected()){
      socket.close();
    }
    errorText = stackWriter.toString();
    errorText = errorText.replaceAll("\t","  ");
    saveStrings("connect_fail.err",new String[]{errorText});
  }
}

void processResponse(JSONObject data){
  int id = -1;
  if(!data.isNull("id")){
    id = data.getInt("id");
  }
  if(id == DISCOVER_COMMAND_ID){
    //its the discovery result
    saveJSONObject(data,"discovery.json");
    discovery = data.getJSONObject("result");
    //parse the discovery tree
    parseDiscovery();
  } else if (id == -1 && !data.isNull("method")){
    notifications.add(new Notification(data,millis()));
  } else if(id != -1){
    println(data);
    Object result = data.get("result");
    String resultString = result.toString();
    String[] resultLines = resultString.split("\n");
    resultText.add(id+") "+methodIdMap.get(id));
    for(String line:resultLines){
      resultText.add(line);
    }
    resultText.add("");
    methodIdMap.remove(methodIdMap);
  }else {
    println(data);
  }
}

void parseDiscovery(){
  discoveryReaddy = false;
  JSONArray jsonMethods = discovery.getJSONArray("methods");
  serverMethods.clear();
  for(int i = 0; i < jsonMethods.size(); i++){
    ServerMethod method = new ServerMethod(jsonMethods.getJSONObject(i),ui,i,discovery);
    if(!method.getName().startsWith("minecraft:notification")){//for now we disguard notificaion methods because we can not send them to the server, in teh future we may be able to do thing with them tho
      serverMethods.add(method);
    }
  }
  sendButton.setIy(10+45*serverMethods.size());
  sendButton.reScale();
  discoveryReaddy = true;
  //print(serverMethods);
}

void mouseWheel(MouseEvent event) {
  float e = event.getCount();
  if(currentMenu == Menu.MANAGE){
    int newScrollValue = (int)(scrollValue + e*-20);
    if(newScrollValue <= 0 && ( e < 0 || newScrollValue > -calculateMaxScrollValue())){
      scrollValue = newScrollValue;
    }
  }
  //println(scrollValue);
}

void exit(){
  super.exit();
  if(socket!= null && socket.isConnected()){
    socket.close();
  }
}

float calculateMaxScrollValue(){
  float outputHeight = 0;
  outputHeight = OUTPUT_TEXT_SIZE * resultText.size();
  return calculateNonResultHeight() + outputHeight;
}

float calculateNonResultHeight(){
  float paramsHeight = 0;
  
  if(workingCommand != null){
    SchemaObject param = workingCommand.getParameterSchema();
      if(param != null){
        paramsHeight = param.getHeight();
      }
  }
  return serverMethods.size()*45 + 50+ paramsHeight;
}

void recalculateInputPositions(){
  if(workingCommand != null){
    SchemaObject param = workingCommand.getParameterSchema();
    if(param != null){
      textSize(SchemaObject.TEXT_SIZE*ui.scale());
      float textWidth = textWidth(workingCommand.getParamName()+":  ");
      param.setLeft(15+textWidth);
      param.setTop(40+45*serverMethods.size());
    }
  }
}

SSLContext setupSslVerificationBypass(){
  TrustManager[] trustAllCerts = new TrustManager[]{
    new X509TrustManager() {
      public java.security.cert.X509Certificate[] getAcceptedIssuers() {
          return new java.security.cert.X509Certificate[0];
      }

      public void checkClientTrusted(X509Certificate[] certs, String authType) {
      }

      public void checkServerTrusted(X509Certificate[] certs, String authType) {
      }
    }
  };
  try{
    SSLContext sc = SSLContext.getInstance("TLS");
    sc.init(null, trustAllCerts, new java.security.SecureRandom());
    return sc;
  } catch(Throwable e){
    e.printStackTrace();
  }
  return null;
}
