package converting;
public class Converter {

    private double xMin;
    private double xMax;
    private double yMin;
    private double yMax;
    private int width;
    private int height;
    private static final double EPSILON = 1e-10;

    public Converter(double xMin, double xMax, double yMin, double yMax) {
        this(xMin, xMax, yMin, yMax, 800, 600);
    }

    public Converter(double xMin, double xMax, double yMin, double yMax, int width, int height) {
        validateCartesianBounds(xMin, xMax, yMin, yMax);
        validateDimensions(width, height);

        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;
        this.width = width;
        this.height = height;
    }

    private void validateCartesianBounds(double xMin, double xMax, double yMin, double yMax) {
        if (Math.abs(xMax - xMin) < EPSILON) {
            throw new IllegalArgumentException("xMax не может быть равен xMin");
        }
        if (Math.abs(yMax - yMin) < EPSILON) {
            throw new IllegalArgumentException("yMax не может быть равен yMin");
        }
        if (xMin >= xMax) {
            throw new IllegalArgumentException("xMin должен быть меньше xMax");
        }
        if (yMin >= yMax) {
            throw new IllegalArgumentException("yMin должен быть меньше yMax");
        }
    }

    private void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Ширина и высота должны быть положительными");
        }
    }

    private double getPixelsPerUnitX() {
        return width / (xMax - xMin);
    }

    private double getPixelsPerUnitY() {
        return height / (yMax - yMin);
    }

    public double xScr2Crt(double xScr) {
        return xMin + xScr / getPixelsPerUnitX();
    }

    public double xCrt2Scr(double xCrt) {
        return (xCrt - xMin) * getPixelsPerUnitX();
    }

    public double yScr2Crt(double yScr) {
        return yMin + (height - yScr) / getPixelsPerUnitY();
    }

    public double yCrt2Scr(double yCrt) {
        return height - (yCrt - yMin) * getPixelsPerUnitY();
    }

    public double getXMin() { return xMin; }
    public double getXMax() { return xMax; }
    public double getYMin() { return yMin; }
    public double getYMax() { return yMax; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public void setCartesianBounds(double xMin, double xMax, double yMin, double yMax) {
        validateCartesianBounds(xMin, xMax, yMin, yMax);
        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;
    }

    public void setDimensions(int width, int height) {
        validateDimensions(width, height);
        this.width = width;
        this.height = height;
    }
}