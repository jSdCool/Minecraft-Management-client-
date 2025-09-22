import processing.data.*;
import processing.core.*;

class ServerMethod{
  
  private String methodName;
  private String description;
  private String paramName = "";
  
  private UiButton button;
  private PGraphics render;
  
  private int midY;
  
  private SchemaObject paramaterSchema = null;
  
  public ServerMethod(JSONObject rawMethod, UiFrame ui,int index, JSONObject discovery){
    methodName = rawMethod.getString("name");
    description = rawMethod.getString("description");
    midY = 10+45*index + 20;
    button = new UiButton(ui, 50, 10+45*index, 400, 40, methodName);
    render = ui.getSource().g;
    
    JSONArray params = rawMethod.getJSONArray("params");
    if(params.size()>0){
      
      JSONObject resolvedSchema = SchemaObject.resolveRefrences(params.getJSONObject(0).getJSONObject("schema"),discovery);
      
      paramaterSchema = SchemaObject.parseSchema(resolvedSchema,ui);
      paramName = params.getJSONObject(0).getString("name");
    }
  }
  
  public void draw(){
    button.draw();
    render.textAlign(PApplet.LEFT,PApplet.CENTER);
    render.textSize(20);
    render.fill(0);
    render.text(description,470,midY);
  }
  
  public boolean isMouseOver(){
    return button.isMouseOver();
  }
  
  
  public String toString(){
    return "Name: "+methodName+", Description: "+description+"\nSchema: "+paramaterSchema;
  }
  
  public String getName(){
    return methodName;
  }
  
  public String getParamName(){
    return paramName;
  }
  
  public SchemaObject getParameterSchema(){
    return paramaterSchema;
  }
}
