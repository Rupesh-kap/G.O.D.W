import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Random;
import javazoom.jl.player.Player;
import javax.swing.*;

public class flpy extends JPanel implements ActionListener,KeyListener {
    //images
    Image bgImage;
    Image birdimg;
    Image toppipeimg;
    Image bottompipeimg;
    Image yogi;

    //Bird
    int birdX=360/8;
    int birdY=640/2;
    int birdwridth=54;
    int birdheight=54;

    class bird{
        int x=birdX;
        int y=birdY;
        int wridth=birdwridth;
        int height=birdheight;
        Image img;
        bird(Image img){
            this.img=img;
        }
    }
    //Pipes
    int pipeX=360;//right of screen
    int pipeY=0;//top of screen
    int pipewridth=64;
    int pipeheight=512;

    class pipe{
        int x=pipeX;
        int y=pipeY;
        int wridth=pipewridth;
        int height=pipeheight;
        Image img;
        boolean passed=false;
        pipe(Image img){
             this.img=img;
        }
    }

    //game logic
    bird bir;

    int velocityX=-4;
    int velocityY=0;
    int gravity=1;
    ArrayList<pipe>pipes;
    Random random =new Random();

    Timer gameloop;
    Timer pipetimer;

    volatile boolean gameover=false;
    boolean gameOverHandled=false;

    double score=0;

   Player player; // AUDIO: Player for audio playback
    Thread audioThread; // AUDIO: Thread to play audio

    flpy() {//Constructor
        setPreferredSize(new Dimension(360,640));
        //setBackground(Color.blue);
        setFocusable(true);//takes  key event
        addKeyListener(this);
         //adding image 
         bgImage=new ImageIcon(getClass().getResource("./bg.jpg")).getImage();
         birdimg=new ImageIcon(getClass().getResource("./bird.jpeg")).getImage();
         toppipeimg=new ImageIcon(getClass().getResource("./top.png")).getImage();
         bottompipeimg=new ImageIcon(getClass().getResource("./bottom.png")).getImage();
         yogi=new ImageIcon(getClass().getResource("./over.jpeg")).getImage();
         //bird
         bir=new bird(birdimg);
         pipes=new ArrayList<pipe>();


         // game timer
         gameloop=new Timer(1000/60,this);//16.66
         gameloop.start();

         //pipe timer
         pipetimer=new Timer(1500,new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                placepipe();
            }   
         });//pipe move every 1.5 sec
         pipetimer.start();

         // AUDIO: Start audio playback in a separate thread, looping until game over
         audioThread = new Thread(new Runnable() {
            public void run() {
                 try {
                    while (!gameover) {
                        try (FileInputStream fis = new FileInputStream("modiji.mp3")) {
                        player = new Player(fis);
                        player.play(); // blocks till audio ends
                    }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
         });
         audioThread.start();
    }
    public void paintComponent(Graphics g){
        super.paintComponent(g);//refers to j pannnel parent class
        draw(g);


    } 
    public void draw(Graphics g){
        //background
        g.drawImage(bgImage,0,0,360,640,null);

        

        // bird
        g.drawImage(bir.img,bir.x,bir.y,bir.wridth,bir.height,null);


        // pipe
        for(int i=0;i<pipes.size();i++){
            pipe p=pipes.get(i);
            g.drawImage(p.img,p.x,p.y,p.wridth,p.height,null);
         }

        //score
        g.setColor(Color.white);
        g.setFont(new Font("Arial",Font.PLAIN,32));
        if(gameover){
            
         g.drawString("Game over:"+ String.valueOf((int)score),10,35);
         //yogi ji
         g.drawImage(yogi,100,200,177,177,null);
        }
        else{
         g.drawString(String.valueOf((int)score),10,35);
        }
     }
     public void move(){
        //bird 
        velocityY+=gravity;
        bir.y +=velocityY;
        bir.y=Math.max(0,bir.y);


        //pipe
        for(int i=0;i<pipes.size();i++){
            pipe p=pipes.get(i);
            p.x+=velocityX;
            if (p.x + p.wridth < 0) {
                pipes.remove(i);
                i--;
                continue;
            }
            //score
            if(!p.passed && bir.x>p.x+p.wridth ){
                p.passed=true;
                score+=0.5;//because of tow pipe up down at a time
            }
    //collision
            if(collision(bir, p)){
            gameover=true;

            }
        }
        if(bir.y>640){
            gameover=true;
        } 
    }
    public void placepipe(){
        int randompipeY=(int)(pipeY - pipeheight/4 - Math.random()*(pipeheight/2));//random height of pipe
        int openspace=640/4;//gap between pipe
        pipe top=new pipe(toppipeimg);
        top.y=randompipeY;
        pipes.add(top);   
        
         pipe bottompipe=new pipe(bottompipeimg);
         bottompipe.y=top.y+pipeheight+openspace;
         pipes.add(bottompipe);      
    }


    public boolean  collision(bird a,pipe b){
        return a.x<b.x+b.wridth && //bird topleft doesnot reach pip top right
             a.x+a.wridth>b.x &&//bird topright..topleft
             a.y<b.y+b.height &&//bird topleft...
             a.y +a.height>b.y;//..


    }
      
    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        // AUDIO: Removed audio player creation here to avoid restarting playback every tick
        
        if(gameover && !gameOverHandled){
            gameOverHandled=true;
            pipetimer.stop();
            gameloop.stop();

            if(player != null){
                player.close();

         audioThread = new Thread(new Runnable() {
            public void run() {
                 try {  FileInputStream fis = new FileInputStream("yogiji.mp3");
                        player = new Player(fis);
                        player.play(); // blocks till audio ends
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

         });
         audioThread.start();

            }
        }
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if(e.getKeyCode()==KeyEvent.VK_SPACE){
            velocityY=-9;//reset velocity to -9 tereforehop
        }
    }
    @Override
    public void keyReleased(KeyEvent e) {
    }
     @Override
    public void keyTyped(KeyEvent e) {
    }
}
//to runc
//javac -cp ".;jlayer-1.0.1.jar" *.java -> for compiling           del temp file
//java -cp ".;jlayer-1.0.1.jar" modi ->running main file 

