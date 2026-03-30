package mainClasses;

import converting.Converter;
import java.awt.*;
import java.util.function.DoubleUnaryOperator;

public class FunctionPainter implements Painter {

    private final Converter converter;
    private DoubleUnaryOperator func;

    private static final Color FUNCTION_COLOR = Color.BLUE;
    private static final BasicStroke FUNCTION_STROKE = new BasicStroke(2);
    private static final double Y_BUFFER_FACTOR = 1.0;
    private static final int Y_SCREEN_BUFFER = 2;
    private static final int MAX_Y_JUMP_FACTOR = 2;

    public FunctionPainter(DoubleUnaryOperator func) {
        this.func = func;
        this.converter = new Converter(-5, 5, -5, 5, 800, 600);
    }


    public Converter getConverter() {
        return converter;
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
        int width = converter.getWidth();
        int height = converter.getHeight();

        if (width <= 0 || height <= 0 || func == null) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(FUNCTION_COLOR);
        g2d.setStroke(FUNCTION_STROKE);

        double yMin = converter.getYMin();
        double yMax = converter.getYMax();
        double yRange = yMax - yMin;
        double yVisibleMin = yMin - yRange * Y_BUFFER_FACTOR;
        double yVisibleMax = yMax + yRange * Y_BUFFER_FACTOR;
        int maxYJump = height * MAX_Y_JUMP_FACTOR;
        int minYScreen = -height * Y_SCREEN_BUFFER;
        int maxYScreen = height * (Y_SCREEN_BUFFER + 1);

        Integer prevX = null;
        Integer prevY = null;

        for (int xScr = 0; xScr < width; xScr++) {
            double crtX = converter.xScr2Crt(xScr);
            double crtY = func.applyAsDouble(crtX);

            if (!isValidPoint(crtY, yVisibleMin, yVisibleMax, converter, minYScreen, maxYScreen)) {
                prevX = null;
                prevY = null;
                continue;
            }

            int yScr = (int) Math.round(converter.yCrt2Scr(crtY));

            if (prevX != null && prevY != null && Math.abs(yScr - prevY) < maxYJump) {
                g2d.drawLine(prevX, prevY, xScr, yScr);
            }

            prevX = xScr;
            prevY = yScr;
        }
    }

    private boolean isValidPoint(double crtY, double yVisibleMin, double yVisibleMax,
                                 Converter converter, int minYScreen, int maxYScreen) {
        if (Double.isNaN(crtY) || Double.isInfinite(crtY)) return false;
        if (crtY < yVisibleMin || crtY > yVisibleMax) return false;

        int yScr = (int) Math.round(converter.yCrt2Scr(crtY));
        return yScr >= minYScreen && yScr <= maxYScreen;
    }

    public void setFunction(DoubleUnaryOperator func) {
        this.func = func;
    }
}
