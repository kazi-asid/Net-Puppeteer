import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class Client {
    public static void main(String[] args) {
        try {
            System.out.println("Connecting to Server...");
            Socket socket = new Socket("127.0.0.1", 9999);
            System.out.println("Connected! Remote Control Active...");

            JFrame frame = new JFrame("Net Puppeteer - Remote Screen");
            frame.setSize(800, 600);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            JLabel screenLabel = new JLabel();
            frame.add(screenLabel);
            frame.setVisible(true);

            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            
            screenLabel.addMouseMotionListener(new MouseAdapter() {
                public void mouseMoved(MouseEvent e) {
                    try {
                        dos.writeInt(1);
                        dos.writeInt(e.getX());
                        dos.writeInt(e.getY());
                        dos.flush();
                    } catch (Exception ex) {}
                }
            });

            screenLabel.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    try {
                        dos.writeInt(2);
                        dos.writeInt(e.getButton());
                        dos.writeInt(0);
                        dos.flush();
                    } catch (Exception ex) {}
                }

                public void mouseReleased(MouseEvent e) {
                    try {
                        dos.writeInt(3);
                        dos.writeInt(e.getButton());
                        dos.writeInt(0);
                        dos.flush();
                    } catch (Exception ex) {}
                }
            });

            while (true) {
                int length = dis.readInt();
                if (length > 0) {
                    byte[] imageBytes = new byte[length];
                    dis.readFully(imageBytes);
                    
                    ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes);
                    BufferedImage image = ImageIO.read(bais);

                    if (image != null) {
                        SwingUtilities.invokeLater(() -> {
                            screenLabel.setIcon(new ImageIcon(image));
                            frame.repaint();
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
