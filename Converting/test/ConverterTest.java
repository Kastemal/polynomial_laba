package test;


import converting.Converter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты класса Converter")

class ConverterTest {

    private static final double DELTA = 1e-9;
    private static final double X_MIN = -10.0;
    private static final double X_MAX = 10.0;
    private static final double Y_MIN = -5.0;
    private static final double Y_MAX = 5.0;
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    private Converter converter;

    @BeforeEach
    void setUp() {
        converter = new Converter(X_MIN, X_MAX, Y_MIN, Y_MAX, WIDTH, HEIGHT);
    }

    @Nested
    @DisplayName("Конструкторы")
    class ConstructorTests {

        @Test
        @DisplayName("Конструктор с 4 параметрами создаёт объект с размерами по умолчанию")
        void constructor4Params_createsWithDefaultSize() {
            Converter c = new Converter(X_MIN, X_MAX, Y_MIN, Y_MAX);
            assertEquals(X_MIN, c.getXMin(), DELTA);
            assertEquals(X_MAX, c.getXMax(), DELTA);
            assertEquals(Y_MIN, c.getYMin(), DELTA);
            assertEquals(Y_MAX, c.getYMax(), DELTA);
            assertEquals(800, c.getWidth());
            assertEquals(600, c.getHeight());
        }

        @Test
        @DisplayName("Конструктор с 6 параметрами создаёт объект с заданными размерами")
        void constructor6Params_createsWithCustomSize() {
            Converter c = new Converter(X_MIN, X_MAX, Y_MIN, Y_MAX, 1024, 768);
            assertEquals(1024, c.getWidth());
            assertEquals(768, c.getHeight());
        }

        @Test
        @DisplayName("Конструктор выбрасывает исключение при xMin >= xMax")
        void constructor_throws_whenXBoundsInvalid() {
            assertThrows(IllegalArgumentException.class, () -> new Converter(10, 5, Y_MIN, Y_MAX));
            assertThrows(IllegalArgumentException.class, () -> new Converter(5, 5, Y_MIN, Y_MAX));
        }

        @Test
        @DisplayName("Конструктор выбрасывает исключение при yMin >= yMax")
        void constructor_throws_whenYBoundsInvalid() {
            assertThrows(IllegalArgumentException.class, () -> new Converter(X_MIN, X_MAX, 5, -5));
            assertThrows(IllegalArgumentException.class, () -> new Converter(X_MIN, X_MAX, 3, 3));
        }

        @Test
        @DisplayName("Конструктор выбрасывает исключение при неположительных размерах")
        void constructor_throws_whenDimensionsInvalid() {
            assertThrows(IllegalArgumentException.class, () -> new Converter(X_MIN, X_MAX, Y_MIN, Y_MAX, 0, HEIGHT));
            assertThrows(IllegalArgumentException.class, () -> new Converter(X_MIN, X_MAX, Y_MIN, Y_MAX, WIDTH, -10));
            assertThrows(IllegalArgumentException.class, () -> new Converter(X_MIN, X_MAX, Y_MIN, Y_MAX, -1, -1));
        }
    }

    @Nested
    @DisplayName("Преобразование абсциссы (ось X)")
    class XConversionTests {

        @Test
        @DisplayName("xCrt2Scr: левая граница → 0 пикселей")
        void xCrt2Scr_leftBoundary_returnsZero() {
            double result = converter.xCrt2Scr(X_MIN);
            assertEquals(0.0, result, DELTA);
        }

        @Test
        @DisplayName("xCrt2Scr: правая граница → width пикселей")
        void xCrt2Scr_rightBoundary_returnsWidth() {
            double result = converter.xCrt2Scr(X_MAX);
            assertEquals(WIDTH, result, DELTA);
        }

        @Test
        @DisplayName("xCrt2Scr: центр диапазона → центр экрана")
        void xCrt2Scr_center_returnsCenter() {
            double centerX = (X_MIN + X_MAX) / 2.0;
            double result = converter.xCrt2Scr(centerX);
            assertEquals(WIDTH / 2.0, result, DELTA);
        }

        @Test
        @DisplayName("xScr2Crt: 0 пикселей → левая граница")
        void xScr2Crt_zeroPixel_returnsLeftBoundary() {
            double result = converter.xScr2Crt(0);
            assertEquals(X_MIN, result, DELTA);
        }

        @Test
        @DisplayName("xScr2Crt: width пикселей → правая граница")
        void xScr2Crt_widthPixel_returnsRightBoundary() {
            double result = converter.xScr2Crt(WIDTH);
            assertEquals(X_MAX, result, DELTA);
        }

        @Test
        @DisplayName("xScr2Crt: центр экрана → центр диапазона")
        void xScr2Crt_centerPixel_returnsCenter() {
            double result = converter.xScr2Crt(WIDTH / 2.0);
            double expected = (X_MIN + X_MAX) / 2.0;
            assertEquals(expected, result, DELTA);
        }

        @ParameterizedTest
        @CsvSource({
                "-10.0, 0",
                "-5.0, 200",
                "0.0, 400",
                "5.0, 600",
                "10.0, 800"
        })
        @DisplayName("xCrt2Scr: параметризованный тест с разными значениями")
        void xCrt2Scr_parameterized(double xCrt, double expectedScr) {
            double result = converter.xCrt2Scr(xCrt);
            assertEquals(expectedScr, result, DELTA);
        }

        @Test
        @DisplayName("Обратимость: xCrt2Scr → xScr2Crt возвращает исходное значение")
        void xConversion_reversibility() {
            double[] testValues = {X_MIN, -5, 0, 5, X_MAX, -7.3, 3.14};
            for (double x : testValues) {
                double scr = converter.xCrt2Scr(x);
                double back = converter.xScr2Crt(scr);
                assertEquals(x, back, DELTA);
            }
        }
    }

    @Nested
    @DisplayName("Преобразование ординаты (ось Y, инвертированная)")
    class YConversionTests {

        @Test
        @DisplayName("yCrt2Scr: верхняя граница (yMax) → 0 пикселей (верх экрана)")
        void yCrt2Scr_topBoundary_returnsZero() {
            double result = converter.yCrt2Scr(Y_MAX);
            assertEquals(0.0, result, DELTA);
        }

        @Test
        @DisplayName("yCrt2Scr: нижняя граница (yMin) → height пикселей (низ экрана)")
        void yCrt2Scr_bottomBoundary_returnsHeight() {
            double result = converter.yCrt2Scr(Y_MIN);
            assertEquals(HEIGHT, result, DELTA);
        }

        @Test
        @DisplayName("yCrt2Scr: центр диапазона → центр экрана по Y")
        void yCrt2Scr_center_returnsCenter() {
            double centerY = (Y_MIN + Y_MAX) / 2.0;
            double result = converter.yCrt2Scr(centerY);
            assertEquals(HEIGHT / 2.0, result, DELTA);
        }

        @Test
        @DisplayName("yScr2Crt: 0 пикселей (верх) → yMax")
        void yScr2Crt_zeroPixel_returnsYMax() {
            double result = converter.yScr2Crt(0);
            assertEquals(Y_MAX, result, DELTA);
        }

        @Test
        @DisplayName("yScr2Crt: height пикселей (низ) → yMin")
        void yScr2Crt_heightPixel_returnsYMin() {
            double result = converter.yScr2Crt(HEIGHT);
            assertEquals(Y_MIN, result, DELTA);
        }

        @Test
        @DisplayName("yScr2Crt: центр экрана → центр диапазона по Y")
        void yScr2Crt_centerPixel_returnsCenter() {
            double result = converter.yScr2Crt(HEIGHT / 2.0);
            double expected = (Y_MIN + Y_MAX) / 2.0;
            assertEquals(expected, result, DELTA);
        }

        @ParameterizedTest
        @CsvSource({
                "5.0, 0",
                "2.5, 150",
                "0.0, 300",
                "-2.5, 450",
                "-5.0, 600"
        })
        @DisplayName("yCrt2Scr: параметризованный тест с инверсией оси Y")
        void yCrt2Scr_parameterized(double yCrt, double expectedScr) {
            double result = converter.yCrt2Scr(yCrt);
            assertEquals(expectedScr, result, DELTA);
        }

        @Test
        @DisplayName("Обратимость: yCrt2Scr → yScr2Crt возвращает исходное значение")
        void yConversion_reversibility() {
            double[] testValues = {Y_MIN, -2.5, 0, 2.5, Y_MAX, -3.7, 1.41};
            for (double y : testValues) {
                double scr = converter.yCrt2Scr(y);
                double back = converter.yScr2Crt(scr);
                assertEquals(y, back, DELTA);
            }
        }
    }

    @Nested
    @DisplayName("Граничные значения и пограничные случаи")
    class EdgeCasesTests {

        @Test
        @DisplayName("Преобразование значения за пределами диапазона (допустимо)")
        void conversion_outOfRange_allowed() {
            double xOutside = X_MAX + 100;
            double xScr = converter.xCrt2Scr(xOutside);
            assertTrue(xScr > WIDTH);

            double yOutside = Y_MIN - 100;
            double yScr = converter.yCrt2Scr(yOutside);
            assertTrue(yScr > HEIGHT);
        }

        @Test
        @DisplayName("Преобразование дробных пиксельных координат")
        void conversion_withFractionalPixels() {
            double xCrt = 2.5;
            double xScr = converter.xCrt2Scr(xCrt);
            double xBack = converter.xScr2Crt(xScr);
            assertEquals(xCrt, xBack, DELTA);

            double yCrt = -1.75;
            double yScr = converter.yCrt2Scr(yCrt);
            double yBack = converter.yScr2Crt(yScr);
            assertEquals(yCrt, yBack, DELTA);
        }

        @Test
        @DisplayName("Работа с очень маленькими диапазонами (проверка точности)")
        void conversion_smallRange_precision() {
            Converter smallConverter = new Converter(0, 1e-6, 0, 1e-6, 100, 100);
            double xCrt = 5e-7;
            double xScr = smallConverter.xCrt2Scr(xCrt);
            double xBack = smallConverter.xScr2Crt(xScr);
            assertEquals(xCrt, xBack, 1e-12);
        }
    }

    @Nested
    @DisplayName("Методы изменения границ и размеров")
    class SetterTests {

        @Test
        @DisplayName("setCartesianBounds обновляет границы и влияет на преобразования")
        void setCartesianBounds_updatesConversions() {
            converter.setCartesianBounds(-20, 20, -10, 10);
            assertEquals(-20, converter.getXMin(), DELTA);
            assertEquals(20, converter.getXMax(), DELTA);
            double xScr = converter.xCrt2Scr(0);
            assertEquals(WIDTH / 2.0, xScr, DELTA);
        }

        @Test
        @DisplayName("setDimensions обновляет размеры и влияет на преобразования")
        void setDimensions_updatesConversions() {
            converter.setDimensions(1000, 800);
            assertEquals(1000, converter.getWidth());
            assertEquals(800, converter.getHeight());
            double xScr = converter.xCrt2Scr(X_MAX);
            assertEquals(1000, xScr, DELTA);
        }

        @Test
        @DisplayName("setCartesianBounds выбрасывает исключение при некорректных границах")
        void setCartesianBounds_throwsOnInvalid() {
            assertThrows(IllegalArgumentException.class, () -> converter.setCartesianBounds(10, 5, Y_MIN, Y_MAX));
        }

        @Test
        @DisplayName("setDimensions выбрасывает исключение при неположительных размерах")
        void setDimensions_throwsOnInvalid() {
            assertThrows(IllegalArgumentException.class, () -> converter.setDimensions(-10, HEIGHT));
        }
    }
}