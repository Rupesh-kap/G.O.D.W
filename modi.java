import javax.swing.*;
public class modi{
public static void main(String[] args) throws Exception {
    /*seting defalut */
    JFrame f=new JFrame("Game Of Dead fly");
   // f.setVisible(true);
    f.setSize(360,640);
    f.setResizable(false);
    f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);     
    f.setLocationRelativeTo(null);
   /*Adiing pannel */
     flpy fp=new flpy();   
     f.add(fp);
     f.pack();
     fp.requestFocus();
     f.setVisible(true);
}
}      