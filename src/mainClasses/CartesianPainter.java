package mainClasses;

import converting.Converter;
import java.awt.*;

public class CartesianPainter implements Painter {

    private final Converter converter;

    private static final Color AXIS_COLOR = Color.BLACK;
    private static final Color TICK_COLOR = Color.RED;
    private static final Color FRACTIONAL_TICK_COLOR = Color.GRAY;
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 10);
    private static final int TICK_LENGTH = 5;
    private static final int FRACTIONAL_TICK_LENGTH = 3;

    public CartesianPainter(Converter converter) {
        this.converter = converter;
    }

    @Override
    public Dimension getSize() {
        return new Dimension(converter.getWidth(), converter.getHeight());
    }

    @Override
    public void setSize(Dimension d) {
        converter.setDimensions(d.width, d.height);
    }

    @Override
    public void setSize(int width, int height) {
        converter.setDimensions(width, height);
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawAxes(g2d);
        drawTicksAndLabels(g2d);
        drawFractionalTicks(g2d);
    }

    private void drawAxes(Graphics2D g2d) {
        int width = converter.getWidth();
        int height = converter.getHeight();

        g2d.setColor(AXIS_COLOR);
        g2d.setStroke(new BasicStroke(1));

        int xZero = (int) Math.round(converter.xCrt2Scr(0));
        int yZero = (int) Math.round(converter.yCrt2Scr(0));

        if (xZero >= 0 && xZero <= width) {
            g2d.drawLine(xZero, 0, xZero, height);
            drawArrowHead(g2d, xZero, 0, 0, -1);
        }

        if (yZero >= 0 && yZero <= height) {
            g2d.drawLine(0, yZero, width, yZero);
            drawArrowHead(g2d, width, yZero, 1, 0);
        }
    }

    private void drawArrowHead(Graphics2D g2d, int x, int y, int dx, int dy) {
        int arrowSize = 5;
        if (dx == 0) {
            g2d.drawLine(x - arrowSize, y + arrowSize * dy, x, y);
            g2d.drawLine(x + arrowSize, y + arrowSize * dy, x, y);
        } else {
            g2d.drawLine(x + arrowSize * dx, y - arrowSize, x, y);
            g2d.drawLine(x + arrowSize * dx, y + arrowSize, x, y);
        }
    }

    private void drawTicksAndLabels(Graphics2D g2d) {
        int width = converter.getWidth();
        int height = converter.getHeight();

        g2d.setColor(TICK_COLOR);
        g2d.setFont(LABEL_FONT);

        double xMin = converter.getXMin();
        double xMax = converter.getXMax();
        double yMin = converter.getYMin();
        double yMax = converter.getYMax();

        int xZero = (int) Math.round(converter.xCrt2Scr(0));
        int yZero = (int) Math.round(converter.yCrt2Scr(0));

        int startX = (int) Math.ceil(xMin);
        int endX = (int) Math.floor(xMax);

        for (int i = startX; i <= endX; i++) {
            if (i == 0) continue;

            int xScr = (int) Math.round(converter.xCrt2Scr(i));
            int yScr = (yZero >= 0 && yZero <= height) ? yZero : height / 2;

            g2d.drawLine(xScr, yScr - TICK_LENGTH, xScr, yScr + TICK_LENGTH);

            String label = String.valueOf(i);
            FontMetrics fm = g2d.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            g2d.drawString(label, xScr - labelWidth / 2, yScr + TICK_LENGTH + fm.getAscent() + 2);
        }

        int startY = (int) Math.ceil(yMin);
        int endY = (int) Math.floor(yMax);

        for (int i = startY; i <= endY; i++) {
            if (i == 0) continue;

            int xScr = (xZero >= 0 && xZero <= width) ? xZero : width / 2;
            int yScr = (int) Math.round(converter.yCrt2Scr(i));

            g2d.drawLine(xScr - TICK_LENGTH, yScr, xScr + TICK_LENGTH, yScr);

            String label = String.valueOf(i);
            FontMetrics fm = g2d.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            g2d.drawString(label, xScr + TICK_LENGTH + 2, yScr + fm.getAscent() / 2);
        }
    }

    private void drawFractionalTicks(Graphics2D g2d) {
        int width = converter.getWidth();
        int height = converter.getHeight();

        g2d.setColor(FRACTIONAL_TICK_COLOR);
        g2d.setStroke(new BasicStroke(1));

        double xMin = converter.getXMin();
        double xMax = converter.getXMax();
        double yMin = converter.getYMin();
        double yMax = converter.getYMax();

        int xZero = (int) Math.round(converter.xCrt2Scr(0));
        int yZero = (int) Math.round(converter.yCrt2Scr(0));

        int startX = (int) Math.ceil(xMin * 2) / 2;
        int endX = (int) Math.floor(xMax * 2) / 2;

        for (double x = startX; x <= endX; x += 0.5) {
            if (Math.abs(x - Math.round(x)) < 0.001) continue;

            int xScr = (int) Math.round(converter.xCrt2Scr(x));
            int yScr = (yZero >= 0 && yZero <= height) ? yZero : height / 2;

            if (xScr >= 0 && xScr <= width) {
                g2d.drawLine(xScr, yScr - FRACTIONAL_TICK_LENGTH, xScr, yScr + FRACTIONAL_TICK_LENGTH);
            }
        }

        int startY = (int) Math.ceil(yMin * 2) / 2;
        int endY = (int) Math.floor(yMax * 2) / 2;

        for (double y = startY; y <= endY; y += 0.5) {
            if (Math.abs(y - Math.round(y)) < 0.001) continue;

            int xScr = (xZero >= 0 && xZero <= width) ? xZero : width / 2;
            int yScr = (int) Math.round(converter.yCrt2Scr(y));

            if (yScr >= 0 && yScr <= height) {
                g2d.drawLine(xScr - FRACTIONAL_TICK_LENGTH, yScr, xScr + FRACTIONAL_TICK_LENGTH, yScr);
            }
        }
    }
}