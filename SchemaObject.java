import processing.data.*;
import java.util.ArrayList;
import java.util.Set;
import java.io.StringReader;
import processing.core.PConstants;

public class SchemaObject{
  
  public static final float LEFT_ADJUST = 5;
  public static final int TEXT_SIZE = 20;
  public static final float COMPOSIT_OBJ_TOP_OFFSET = 20;
  public static final float VERTICAL_TOTAL_PADDING = 10;
  public static final float INPUT_HEIGHT = 23;
  
  private ArrayList<String> keys = new ArrayList<>();
  protected ArrayList<SchemaObject> inputs = new ArrayList<>();
  
  protected UiFrame ui;
  
  protected float top=0,left=0;
  
  /**Create a new schema object for the provided scheam
  @param rawSchema  The raw json scheam that has allready had any refrences fully resolved
  */
  private SchemaObject(JSONObject rawSchema, UiFrame ui){
    //System.out.println("==========");
    //System.out.println("Parsing schema object: "+rawSchema);
    Set<String> jsonKeys = rawSchema.keys();
    for(String key: jsonKeys){
      keys.add(key);
      inputs.add(parseSchema(rawSchema.getJSONObject(key),ui));
    }
    this.ui = ui;
    //calculate UI size and positions for the player inputs
  }
  
  /**Inrnal default constructor used for sub classes that do not themselfs want the underlying bagage of the schema to be present 
  */
  protected SchemaObject(UiFrame ui){ 
    this.ui = ui;
  }
  
  public void draw(){
    ui.getSource().fill(0xFF93F77D);
    ui.getSource().stroke(0);
    ui.getSource().strokeWeight(1);
    ui.getSource().rect(left,top,getWidth(),getHeight());
    
    float runningTop = top + VERTICAL_TOTAL_PADDING/2;
    for(int i=0;i<inputs.size();i++){
      SchemaObject o = inputs.get(i);
      ui.getSource().fill(0);
      ui.getSource().textSize(ui.scale()*TEXT_SIZE);
      ui.getSource().textAlign(PConstants.LEFT,PConstants.TOP);
      ui.getSource().text(keys.get(i)+":",left+LEFT_ADJUST,runningTop);
      o.draw();
      if(isCompositType(o)){
        runningTop+=COMPOSIT_OBJ_TOP_OFFSET; //if this is a composit type then add some additional length to its top so it renders below the text
      }
      runningTop += o.getHeight();
    }
  }
  
  //for objects and array the top is moved to the next line and for non composit types it is the same line
  public void setTop(float top){
    this.top = top;
    //each element should set their top to what is told to them by their parent
    float runningTop = top + VERTICAL_TOTAL_PADDING/2;
    for(SchemaObject o : inputs){//isCompositType(o)
      if(isCompositType(o)){
        runningTop += COMPOSIT_OBJ_TOP_OFFSET; //if this is a composit type then add some additional length to its top so it renders below the text
      }
      o.setTop(runningTop);
      runningTop += o.getHeight();
    }
    
  }
  
  //for objects and arrays the left is set to the start of the text position and for non composit types it is set to the end of the text
  public void setLeft(float left){
    //each element should set their left to what is told to them by their parent
    this.left = left;
    for(int i=0;i<inputs.size();i++){
      SchemaObject o = inputs.get(i);
      if(isCompositType(o)){
        o.setLeft(left + LEFT_ADJUST);
      }else{
        //set the left at the end of the text
        ui.getSource().textSize(ui.scale()*TEXT_SIZE);
        float textWidth = ui.getSource().textWidth(keys.get(i)+": ");
        o.setLeft(left + LEFT_ADJUST + textWidth);
      }
    }
  }
  
  //TODO scaling
  public float getHeight(){
    float height = 0;
    for(SchemaObject o : inputs){
      height += o.getHeight();
      if(isCompositType(o)){
        height += COMPOSIT_OBJ_TOP_OFFSET;
      }
    }
    return height + VERTICAL_TOTAL_PADDING;
  }
  
  public float getWidth(){
    float width = 0;
    for(int i=0;i<inputs.size();i++){
      SchemaObject o = inputs.get(i);
      if(isCompositType(o)){
        //if the object is an object or array
        width = Math.max(width,o.getWidth());
      } else {
        //if the object is not a compoit type
        //calculate the object width by getting the length of the text and adding it to the input field length
        ui.getSource().textSize(ui.scale()*TEXT_SIZE);
        float textWidth = ui.getSource().textWidth(keys.get(i)+": ");
        
        width = Math.max(width,o.getWidth()+textWidth);
      }
    }
    return width + LEFT_ADJUST * 2;
  }
  
  public boolean isEmpty(){
    for(SchemaObject o : inputs){
      if(!o.isEmpty()){
        return false;
      }
    }
    return true;
  }
  
  public static SchemaObject parseSchema(JSONObject rawSchema, UiFrame ui){
    //so apperently the typed_game_rule schmea contains a field named type that is in fact a json object, so we need to be prepaired for that
    String type = null;
    Object typetype = rawSchema.get("type");
    if(typetype instanceof JSONArray){//if for some horrible reason the type is an array. the only multy type in game curerny is int or bool so use that
      return new SchemaIntOrBoolean(ui);
    }
    try{
      type = rawSchema.getString("type");
    } catch(Exception e){} //if type is a field and not the type of this object then we need to catch an exception here
    if(type == null){
      return new SchemaObject(rawSchema, ui);
    }
    switch(type){
      case "array":
        return new SchemaArray(rawSchema.getJSONObject("items"),ui);
      case "boolean":
        return new SchemaBoolean(ui);
      case "integer":
        return new SchemaInt(ui);
      case "string":
        return new SchemaString(ui);
      case "object":
        return new SchemaObject(rawSchema.getJSONObject("properties"), ui);
      default:
        return new SchemaObject(rawSchema, ui);
    }
    //return null;
  }
  
  public static JSONObject resolveRefrences(JSONObject unRefed, JSONObject discovery){
    //this method is not a all compelx or confusing or ineffishen. There is no need to fact check that statement because it is 100% true
    
    unRefed = copyJSONObject(unRefed);
    Set<String> jsonKeys = unRefed.keys();
    for(String key: jsonKeys){
      //surface level keys, ref shouldb be the only thing here!
      if(key.equals("$ref")){
        JSONObject refed = resolveSingleRefrence(unRefed.getString("$ref"),discovery);
        return resolveRefrences(refed, discovery);
      }
      try{
        if(unRefed.getJSONObject(key) != null){//otherwise if this an object,
          //go through it to resolve any refrences
          Set<String> componetKeys = unRefed.getJSONObject(key).keys();
          for(String componentKey: componetKeys){
            if(componentKey.equals("$ref")){
              JSONObject refed = resolveSingleRefrence(unRefed.getJSONObject(key).getString("$ref"),discovery);
              unRefed.setJSONObject(key,resolveRefrences(refed,discovery));
              continue;
            }
            try{
              if(unRefed.getJSONObject(key).getJSONObject(componentKey) != null){//otherwise if this another object,
                //do it all again, go through thi next level to check of its a ref
                Set<String> componetKeys2 = unRefed.getJSONObject(key).getJSONObject(componentKey).keys();
                for(String componentKey2: componetKeys2){
                  if(componentKey2.equals("$ref")){
                    JSONObject refed = resolveSingleRefrence(unRefed.getJSONObject(key).getJSONObject(componentKey).getString("$ref"),discovery);
                    unRefed.getJSONObject(key).setJSONObject(componentKey,resolveRefrences(refed,discovery));
                  }
                }
              }
            }catch(Exception e){
              //it was not an object that we were looking at
            }
          }
        }
      }catch (Exception e){
        //it was not an object that we were looking at
      }
    }
    return unRefed;
  }
  
  private static JSONObject resolveSingleRefrence(String refString, JSONObject discovery){
    String[] refPath = refString.split("/");
    JSONObject extract = discovery;
    for(int i =1; i<refPath.length;i++){
      extract = extract.getJSONObject(refPath[i]);
    }
    String scheType = extract.getString("type");
    if(scheType.equals("object")){
      return extract.getJSONObject("properties");
    }else{
      return extract;
    }
  }
  
  public static JSONObject copyJSONObject(JSONObject in){
    return new JSONObject(new StringReader(in.toString()));
  }
  
  @Override
  public String toString(){
    StringBuilder sb = new StringBuilder();
    sb.append("{");
    for(int i=0;i<keys.size();i++){
      sb.append(keys.get(i));
      sb.append(": ");
      sb.append(inputs.get(i).toString());
      sb.append(",");
    }
    sb.append("}");
    return sb.toString();
  }
  
  static boolean isCompositType(SchemaObject o){
    return !(o instanceof SchemaBoolean) && !(o instanceof SchemaInt) && !(o instanceof SchemaString);
  }
  
  public void mouseClicked(){
    for(SchemaObject o : inputs){
      o.mouseClicked();
    }
  }
  
  public void keyPressed(){
    for(SchemaObject o : inputs){
      o.keyPressed();
    }
  }
  
  public void keyReleased(){
    for(SchemaObject o : inputs){
      o.keyReleased();
    }
  }
  
  public void keyTyped(){
    for(SchemaObject o : inputs){
      o.keyTyped();
    }
  }
  
  public Object getJSON(){
    JSONObject result = new JSONObject();
    for(int i=0;i<inputs.size();i++){
      if(!inputs.get(i).isEmpty()){
        result.put(keys.get(i),inputs.get(i).getJSON());
      }
    }
    return result;
  }
}
