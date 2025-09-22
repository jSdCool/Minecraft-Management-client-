import processing.data.*;
import java.util.ArrayList;
import java.util.Set;

public class SchemaArray extends SchemaObject{
  
  private JSONObject internalSchema;
  
  private UiButton addComp, removeComp;
  
  protected SchemaArray(JSONObject internalSchema, UiFrame ui){
    super(ui);
    this.internalSchema =  internalSchema;
    inputs.add(SchemaObject.parseSchema(internalSchema,ui));
    
    addComp = new UiButton(ui,0,0,INPUT_HEIGHT-4,INPUT_HEIGHT-4,"+");
    removeComp = new UiButton(ui,0,0,INPUT_HEIGHT-4,INPUT_HEIGHT-4,"-");
    
    addComp.setStrokeWeight(1);
    removeComp.setStrokeWeight(1);
    
    addComp.setColor(255,0);
    removeComp.setColor(255,0);
  }
  
  public void draw(){
    ui.getSource().fill(0xFFF7B87D);
    ui.getSource().stroke(0);
    ui.getSource().strokeWeight(1);
    ui.getSource().rect(left,top,getWidth(),getHeight());
    
    addComp.draw();
    removeComp.draw();
    
    for(SchemaObject o : inputs){
      o.draw();
    }
  }
  
  //for objects and array the top is moved to the next line and for non composit types it is the same line
  public void setTop(float top){
    this.top = top;
    float runningTop = top + VERTICAL_TOTAL_PADDING/2;
    addComp.setIy(runningTop);
    addComp.reScale();
    removeComp.setIy(runningTop);
    removeComp.reScale();
    runningTop += INPUT_HEIGHT;
    for(SchemaObject o : inputs){
      o.setTop(runningTop);
      runningTop += o.getHeight();
    }
  }
  
  //for objects and arrays the left is set to the start of the text position and for non composit types it is set to the end of the text
  public void setLeft(float left){
    this.left = left;
    addComp.setIx(left + LEFT_ADJUST);
    addComp.reScale();
    removeComp.setIx(left + INPUT_HEIGHT+ LEFT_ADJUST);
    removeComp.reScale();
    for(SchemaObject o : inputs){
      o.setLeft(left + LEFT_ADJUST);
    }
  }
  
  public float getHeight(){
    float acc = 0;
    acc += INPUT_HEIGHT;
    for(SchemaObject o : inputs){
      acc+= o.getHeight();
    }
    return VERTICAL_TOTAL_PADDING + acc;
  }
  
  public float getWidth(){
    float width = 2*INPUT_HEIGHT;
    for(int i=0;i<inputs.size();i++){
      SchemaObject o = inputs.get(i);
      width = Math.max(width,o.getWidth());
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
  
  @Override
  public String toString(){
    return "["+String.join(",",inputs.stream().map(x -> x.toString()).toArray(String[]::new))+"]";
  }
  
  public void mouseClicked(){
    if(addComp.isMouseOver()){
      inputs.add(SchemaObject.parseSchema(internalSchema,ui));
      ((Mincraft_server_management)ui.getSource()).recalculateInputPositions();
    }
    
    if(removeComp.isMouseOver()){
      if(inputs.size() >0){
        inputs.remove(inputs.size()-1);
        ((Mincraft_server_management)ui.getSource()).recalculateInputPositions();
      }
    }
    super.mouseClicked();
  }
  
  public Object getJSON(){
    JSONArray result = new JSONArray();
    for(int i=0;i<inputs.size();i++){
      if(!inputs.get(i).isEmpty()){
        Object rj = inputs.get(i).getJSON();
        jsonArrayAppendUnknown(result,rj);
        //if(rj instanceof String){
        //  result.append((String)rj);
        //} else if(rj instanceof JSONObject){
        //  result.append((JSONObject)rj);
        //} else if(rj instanceof JSONArray){
        //  result.append((JSONArray)rj);
        //}else if(rj instanceof Integer){
        //  result.append((Integer)rj);
        //}else if(rj instanceof Boolean){
        //  result.append((Boolean)rj);
        //}else if(rj instanceof Double){
        //  result.append((Double)rj);
        //}else if(rj instanceof Float){
        //  result.append((Float)rj);
        //}else if(rj instanceof Long){
        //  result.append((Long)rj);
        //}
      }
    }
    return result;
  }
  
  public static void jsonArrayAppendUnknown(JSONArray arr, Object append){
    if(append instanceof String){
      arr.append((String)append);
    } else if(append instanceof JSONObject){
      arr.append((JSONObject)append);
    } else if(append instanceof JSONArray){
      arr.append((JSONArray)append);
    }else if(append instanceof Integer){
      arr.append((Integer)append);
    }else if(append instanceof Boolean){
      arr.append((Boolean)append);
    }else if(append instanceof Double){
      arr.append((Double)append);
    }else if(append instanceof Float){
      arr.append((Float)append);
    }else if(append instanceof Long){
      arr.append((Long)append);
    }
  }
}
