import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import javax.imageio.ImageIO;

public class Server {
    public static void main(String[] args) {
        try {
            System.out.println("Server started on Port 9999...");
            ServerSocket serverSocket = new ServerSocket(9999);
            Socket socket = serverSocket.accept();
            System.out.println("Client Connected! Starting Control System...");

            Robot robot = new Robot();
            Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());

            DataInputStream dis = new DataInputStream(socket.getInputStream());
            
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            new Thread(() -> {
                try {
                    while (true) {
                        int type = dis.readInt();
                        int x = dis.readInt();
                        int y = dis.readInt();

                        if (type == 1) {
                            robot.mouseMove(x, y);
                        } else if (type == 2) {
                            if (x == 1) robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
                            if (x == 3) robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
                        } else if (type == 3) {
                            if (x == 1) robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
                            if (x == 3) robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Client Disconnected (Command Thread Stopped)");
                }
            }).start();

            while (true) {
                BufferedImage screenshot = robot.createScreenCapture(screenRect);

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(screenshot, "jpg", baos);
                byte[] imageBytes = baos.toByteArray();

                dos.writeInt(imageBytes.length);
                dos.write(imageBytes);
                dos.flush();

                Thread.sleep(20);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
