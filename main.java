import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Renderer().createAndShowGUI());
    }
}

class Renderer extends JPanel implements KeyListener {
    private final int WIDTH = 400;
    private final int HEIGHT = 400;
    private BufferedImage buffer;

    private double lightX = 0.0;
    private double lightY = 0.0;
    private double lightZ = 0.0;

    private final double camX = 0.0, camY = 0.0, camZ = 0.0;

    private final double planeZ = -100.0;

    private final double Ka = 0.15;
    private final double Kd = 0.7;
    private final double Ks = 0.7;
    private final double shininess = 30.0;

    private final double Ia = 0.2;
    private final double Ip = 1.0;

    private final double ObjR = 0.0;
    private final double ObjG = 0.0;
    private final double ObjB = 1.0;

    Renderer() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(this);
        buffer = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        render();
    }

    void createAndShowGUI() {
        JFrame f = new JFrame("Phong shaded blue rectangle - use arrow keys to move light (white)");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.getContentPane().add(this);
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
        SwingUtilities.invokeLater(() -> this.requestFocusInWindow());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(buffer, 0, 0, null);

        int lx = worldToPixelX(lightX);
        int ly = worldToPixelY(lightY);
        g.setColor(Color.WHITE);
        g.fillOval(lx - 6, ly - 6, 12, 12);
        g.setColor(Color.BLACK);
        g.drawOval(lx - 6, ly - 6, 12, 12);
    }

    private int worldToPixelX(double wx) {
        double px = (wx + 100.0) / 200.0 * WIDTH;
        return (int) Math.round(px);
    }

    private int worldToPixelY(double wy) {
        double py = (100.0 - wy) / 200.0 * HEIGHT;
        return (int) Math.round(py);
    }

    private void render() {
        double Nx = 0.0, Ny = 0.0, Nz = 1.0;

        for (int py = 0; py < HEIGHT; py++) {
            double worldY = 100.0 - (py + 0.5) * (200.0 / HEIGHT);
            for (int px = 0; px < WIDTH; px++) {
                double worldX = (px + 0.5) * (200.0 / WIDTH) - 100.0;

                double Px = worldX;
                double Py = worldY;
                double Pz = planeZ;

                double Lx = lightX - Px;
                double Ly = lightY - Py;
                double Lz = lightZ - Pz;
                double Llen = Math.sqrt(Lx * Lx + Ly * Ly + Lz * Lz);
                if (Llen == 0) Llen = 1e-6;
                Lx /= Llen; Ly /= Llen; Lz /= Llen;

                double Vx = camX - Px;
                double Vy = camY - Py;
                double Vz = camZ - Pz;
                double Vlen = Math.sqrt(Vx * Vx + Vy * Vy + Vz * Vz);
                if (Vlen == 0) Vlen = 1e-6;
                Vx /= Vlen; Vy /= Vlen; Vz /= Vlen;

                double NdotL = Nx * Lx + Ny * Ly + Nz * Lz;
                if (NdotL < 0) NdotL = 0.0;

                double Rx = 2.0 * NdotL * Nx - Lx;
                double Ry = 2.0 * NdotL * Ny - Ly;
                double Rz = 2.0 * NdotL * Nz - Lz;
                double Rlen = Math.sqrt(Rx * Rx + Ry * Ry + Rz * Rz);
                if (Rlen == 0) Rlen = 1e-6;
                Rx /= Rlen; Ry /= Rlen; Rz /= Rlen;

                double RdotV = Rx * Vx + Ry * Vy + Rz * Vz;
                if (RdotV < 0) RdotV = 0.0;

                double ambientR = Ia * Ka * ObjR;
                double ambientG = Ia * Ka * ObjG;
                double ambientB = Ia * Ka * ObjB;

                double diffuseFactor = Ip * Kd * NdotL;
                double diffuseR = diffuseFactor * ObjR;
                double diffuseG = diffuseFactor * ObjG;
                double diffuseB = diffuseFactor * ObjB;

                double specFactor = 0.0;
                if (NdotL > 0) {
                    specFactor = Ip * Ks * Math.pow(RdotV, shininess);
                }
                double specR = specFactor * 1.0;
                double specG = specFactor * 1.0;
                double specB = specFactor * 1.0;

                double finalR = ambientR + diffuseR + specR;
                double finalG = ambientG + diffuseG + specG;
                double finalB = ambientB + diffuseB + specB;

                finalR = Math.max(0.0, Math.min(1.0, finalR));
                finalG = Math.max(0.0, Math.min(1.0, finalG));
                finalB = Math.max(0.0, Math.min(1.0, finalB));

                int ir = (int) Math.round(finalR * 255.0);
                int ig = (int) Math.round(finalG * 255.0);
                int ib = (int) Math.round(finalB * 255.0);

                int rgb = (ir << 16) | (ig << 8) | ib;
                buffer.setRGB(px, py, rgb);
            }
        }
    }

    private void moveLight(double dx, double dy) {
        lightX += dx;
        lightY += dy;
        render();
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        double step = 10.0;
        if (code == KeyEvent.VK_LEFT) {
            moveLight(-step, 0);
        } else if (code == KeyEvent.VK_RIGHT) {
            moveLight(step, 0);
        } else if (code == KeyEvent.VK_UP) {
            moveLight(0, step);
        } else if (code == KeyEvent.VK_DOWN) {
            moveLight(0, -step);
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}