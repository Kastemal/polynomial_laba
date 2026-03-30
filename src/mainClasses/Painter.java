package mainClasses;

import java.awt.Dimension;
import java.awt.Graphics;

public interface Painter {
    Dimension getSize();
    void setSize(Dimension d);
    void setSize(int width, int height);
    void paint(Graphics g);
}