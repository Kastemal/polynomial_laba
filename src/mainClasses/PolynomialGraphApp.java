package mainClasses;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class PolynomialGraphApp extends JFrame {

    private final int MIN_SZ = GroupLayout.PREFERRED_SIZE;
    private final int MAX_SZ = GroupLayout.DEFAULT_SIZE;

    private JPanel mainPanel;
    private JPanel controlPanel;

    private JLabel lblXMin, lblXMax, lblYMin, lblYMax;
    private JSpinner xMin, xMax, yMin, yMax;
    private SpinnerNumberModel nmXMin, nmXMax, nmYMin, nmYMax;

    private JCheckBox cbPoints, cbGraph;

    private FunctionPainter fp;
    private CartesianPainter cp;

    private InterpolatingPolynomial poly = new InterpolatingPolynomial();
    private Map<Double, Double> points = new LinkedHashMap<>();

    public PolynomialGraphApp(){
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600));
        setTitle("Интерполяционный полином");

        var gl = new GroupLayout(getContentPane());
        setLayout(gl);

        fp = new FunctionPainter(x -> poly.calc(x)); //////////// Что это?
        cp = new CartesianPainter(fp.getConverter());

        mainPanel = new JPanel(){
            @Override
            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                cp.paint(g);
                if (cbGraph.isSelected()) {
                    g.setColor(Color.BLUE);
                    fp.paint(g);
                }
                if (cbPoints.isSelected()) {
                    g.setColor(Color.GREEN);
                    for (var entry : points.entrySet()) {

                        int xScr = (int) Math.round(fp.getConverter().xCrt2Scr(entry.getKey()));
                        int yScr = (int) Math.round(fp.getConverter().yCrt2Scr(entry.getValue()));
                        g.fillOval(xScr - 4, yScr - 4, 8, 8);
                    }
                }
            }
        };

        mainPanel.setBackground(Color.WHITE);

        mainPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = mainPanel.getWidth();
                int h = mainPanel.getHeight();
                fp.setSize(w, h);
                cp.setSize(w, h);
            }
        });

        mainPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e){

                double clickX = fp.getConverter().xScr2Crt(e.getX());
                double clickY = fp.getConverter().yScr2Crt(e.getY());


                for (double px : points.keySet()) {
                    if (Math.abs(px - clickX) < 0.01) return;
                }

                points.put(clickX, clickY);
                poly = new InterpolatingPolynomial();

                points.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> poly.addPoint(entry.getKey(), entry.getValue()));

                fp.setFunction(x -> poly.calc(x));
                mainPanel.repaint();
            }
        });

        controlPanel = new JPanel();
        var cpLayout = new GroupLayout(controlPanel);
        controlPanel.setLayout(cpLayout);

        lblXMin = new JLabel("xMin");
        lblXMax = new JLabel("xMax");
        nmXMin = new SpinnerNumberModel(-5.0, -100.0, 4.9, 0.1);
        nmXMax = new SpinnerNumberModel(5.0, -4.9, 100.0, 0.1);
        xMin = new JSpinner(nmXMin);
        xMax = new JSpinner(nmXMax);

        lblYMin = new JLabel("Ymin");
        lblYMax = new JLabel("Ymax");
        nmYMin = new SpinnerNumberModel(-5.0, -100.0, 4.9, 0.1);
        nmYMax = new SpinnerNumberModel(5.0, -4.9, 100.0, 0.1);
        yMin = new JSpinner(nmYMin);
        yMax = new JSpinner(nmYMax);

        xMin.addChangeListener(e -> {
            nmXMax.setMinimum((double) nmXMin.getValue() + 0.1);
            updateBounds();
        });
        xMax.addChangeListener(e -> {
            nmXMin.setMaximum((double) nmXMax.getValue() - 0.1);
            updateBounds();
        });
        yMin.addChangeListener(e -> {
            nmYMax.setMinimum((double) nmYMin.getValue() + 0.1);
            updateBounds();
        });
        yMax.addChangeListener(e -> {
            nmYMin.setMaximum((double) nmYMax.getValue() - 0.1);
            updateBounds();
        });

        cbPoints = new JCheckBox("Отображать точки", true);
        cbGraph = new JCheckBox("Отображать график", true);
        cbPoints.addActionListener(e -> mainPanel.repaint());
        cbGraph.addActionListener(e -> mainPanel.repaint());

        cpLayout.setVerticalGroup(cpLayout.createSequentialGroup()
                .addGap(8)
                .addGroup(cpLayout.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(xMin, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(xMax, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(lblXMin, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(lblXMax, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(cbPoints, MIN_SZ, MIN_SZ, MIN_SZ))
                .addGap(8)
                .addGroup(cpLayout.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(yMin, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(yMax, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(lblYMin, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(lblYMax, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(cbGraph, MIN_SZ, MIN_SZ, MIN_SZ))
                .addGap(8));

        cpLayout.setHorizontalGroup(cpLayout.createSequentialGroup()
                .addGap(8)
                .addGroup(cpLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(lblXMin, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addGap(8)
                        .addComponent(lblYMin, MIN_SZ, MIN_SZ, MIN_SZ))
                .addGap(8)
                .addGroup(cpLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(xMin, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addGap(8)
                        .addComponent(yMin, MIN_SZ, MIN_SZ, MIN_SZ))
                .addGap(24)
                .addGroup(cpLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(lblXMax, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addGap(8)
                        .addComponent(lblYMax, MIN_SZ, MIN_SZ, MIN_SZ))
                .addGap(8)
                .addGroup(cpLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(xMax, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addGap(8)
                        .addComponent(yMax, MIN_SZ, MIN_SZ, MIN_SZ))
                .addGap(30, 30, Integer.MAX_VALUE)
                .addGroup(cpLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(cbPoints, MIN_SZ, MIN_SZ, MIN_SZ)
                        .addComponent(cbGraph, MIN_SZ, MIN_SZ, MIN_SZ))
                .addGap(8));

        gl.setVerticalGroup(gl.createSequentialGroup()
                .addGap(8)
                .addComponent(mainPanel, MAX_SZ, MAX_SZ, MAX_SZ)
                .addGap(8)
                .addComponent(controlPanel, MIN_SZ, MIN_SZ, MIN_SZ)
                .addGap(8));

        gl.setHorizontalGroup(gl.createSequentialGroup()
                .addGap(8)
                .addGroup(gl.createParallelGroup()
                        .addComponent(mainPanel)
                        .addComponent(controlPanel))
                .addGap(8));

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void updateBounds() {
        fp.getConverter().setCartesianBounds(
                (double) xMin.getValue(),
                (double) xMax.getValue(),
                (double) yMin.getValue(),
                (double) yMax.getValue()
        );
        mainPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PolynomialGraphApp());
    }
}