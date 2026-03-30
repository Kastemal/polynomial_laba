package test.polynomial;

import mainClasses.InterpolatingPolynomial;
import mainClasses.Lagrange;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SpeedTest {
    @Test
    @DisplayName("Время добавления точки в полином Ньютона")
    void testAddPointTime() {
        int[] sizes = {100, 200, 300, 500};
        int measurements = 10;
        System.out.println("\n=== Время добавления точки в полином Ньютона ===");
        System.out.println("Метод: усреднение по " + measurements + " измерениям (System.nanoTime)");
        System.out.println("Сценарий: добавление точки в конец (инкрементальное обновление)\n");

        System.out.printf("| %-20s | %-25s | %-15s |\n", "Размер полинома", "Среднее время добавления", "Статус");
        System.out.println("|--------------------|---------------------------|-----------------|");

        for (int size : sizes) {

            InterpolatingPolynomial ip = new InterpolatingPolynomial();
            for (int i = 0; i < size; i++) {
                ip.addPoint(i * 0.5, Math.sin(i) * 10 + i * i);
            }

            long totalTimeNanos = 0;


            for (int m = 0; m < measurements; m++) {
                double newX = size * 10.0 + m;
                double newY = Math.sin(newX) * 10 + newX * newX;

                long start = System.nanoTime();
                ip.addPoint(newX, newY);
                long elapsed = System.nanoTime() - start;

                totalTimeNanos += elapsed;


                ip.removePoint(newX);
            }


            double avgTimeMs = (totalTimeNanos / (double) measurements) / 1_000_000.0;


            String status = (avgTimeMs >= 0 && avgTimeMs < 1000) ? "✓ OK" : "⚠ Проверить";

            System.out.printf("| %-20d | %-23.4f мс | %-15s |\n", size, avgTimeMs, status);


        }

        System.out.println("|--------------------|---------------------------|-----------------|");
        System.out.println();
    }
    @Test
    void testConstructionTime() {
        int[] sizes = { 300, 500};

        System.out.println("\n=== Сравнение времени построения полиномов ===\n");
        System.out.printf("| %-10s | %-15s | %-15s | %-15s |\n", "Точек (N)", "Лагранж (мс)", "Ньютон (мс)", "Эффективность");

        for (int n : sizes) {
            Map<Double, Double> points = new HashMap<>();
            for (int i = 0; i < n; i++) {
                points.put(Math.random() * 100, Math.random() * 100);
            }

            long start = System.currentTimeMillis();
            Lagrange lagrange = new Lagrange(points);
            long lagrangeTime = System.currentTimeMillis() - start;

            start = System.currentTimeMillis();
            InterpolatingPolynomial newton = new InterpolatingPolynomial(points);
            long newtonTime = System.currentTimeMillis() - start;

            double ratio = (newtonTime == 0) ? Double.POSITIVE_INFINITY : (double) lagrangeTime / newtonTime;
            String ratioStr = (ratio == Double.POSITIVE_INFINITY) ? "∞" : String.format("%.2f раз", ratio);


            System.out.printf("| %-10d | %-15d | %-15d | %-15s |\n", n, lagrangeTime, newtonTime, ratioStr);
            assertTrue(lagrangeTime/newtonTime>10);
        }
        System.out.println();
    }


}