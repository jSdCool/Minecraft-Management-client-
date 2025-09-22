public class SchemaInt extends SchemaObject{
  
  protected SchemaInt(UiFrame ui){
    super(ui);
    content = new UiTextBox(ui, 0,0,INPUT_HEIGHT*10,INPUT_HEIGHT-2);
    content.setAllowList("1234567890");
    content.setPlaceHolder("Number here");
    content.setStrokeWeight(1);
    content.setColors(255,0);
  }
  
  private UiTextBox content;
  
  public void draw(){
    content.draw();
  }
  
  //for objects and array the top is moved to the next line and for non composit types it is the same line
  public void setTop(float top){
    this.top = top;
    content.setY(top);
  }
  
  //for objects and arrays the left is set to the start of the text position and for non composit types it is set to the end of the text
  public void setLeft(float left){
    this.left = left;
    content.setX(left);
  }
  
  public float getHeight(){
    return INPUT_HEIGHT;
  }
  
  public float getWidth(){
    return content.getWidth();
  }
  
  public boolean isEmpty(){
    return content.getContence().isEmpty();
  }
  
  @Override
  public String toString(){
    return "Int";
  }
  
  public void mouseClicked(){
    content.mouseClicked();
  }
  
  public void keyPressed(){
    content.keyPressed();
  }
  
  public void keyReleased(){
    content.keyReleased();
  }
  
  public void keyTyped(){
    content.keyTyped();
  }
  
  public Object getJSON(){
    return Integer.parseInt(content.getContence());
  }
}
