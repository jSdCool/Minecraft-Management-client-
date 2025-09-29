public class SchemaBoolean extends SchemaObject{
  
  protected SchemaBoolean(UiFrame ui){
    super(ui);
    check = new UiButton(ui,0,0,INPUT_HEIGHT-2,INPUT_HEIGHT-2);
    check.setStrokeWeight(1);
    check.setColor(255,0);
  }
  
  UiButton check;
  boolean enabled = false;
  
  public void draw(){
    if(enabled){
      ui.getSource().stroke(255,0,0);
      ui.getSource().strokeWeight(4);
      ui.getSource().line(check.x,check.y+check.lengthY/2,check.x+check.lengthX/2,check.y+check.lengthY);
      ui.getSource().line(check.x+check.lengthX,check.y,check.x+check.lengthX/2,check.y+check.lengthY);
    }
    check.draw();
    //if(enabled){
    //  check.setColor(0xFFFA0008,0);
    //}else{
    //  check.setColor(255,0);
    //}
  }
  
  //for objects and array the top is moved to the next line and for non composit types it is the same line
  public void setTop(float top){
    this.top=top;
    check.setIy(top);
    check.reScale();
  }
  
  //for objects and arrays the left is set to the start of the text position and for non composit types it is set to the end of the text
  public void setLeft(float left){
    this.left = left;
    check.setIx(left);
    check.reScale();
  }
  
  public float getHeight(){
    return INPUT_HEIGHT;
  }
  
  public float getWidth(){
    return INPUT_HEIGHT;
  }
  
  public boolean isEmpty(){
    return false;
  }
  
  @Override
  public String toString(){
    return "Boolean";
  }
  
  public void mouseClicked(){
    if(check.isMouseOver()){
      enabled = !enabled;
    }
  }
  
  public Object getJSON(){
    return enabled;
  }
}
