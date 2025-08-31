
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GraphPanel extends JPanel {

    private List<Double> dataPoints;
    private Color lineColor = new Color(0x34, 0x98, 0xDB); // Blue line
    private Color pointColor = new Color(0xE7, 0x4C, 0x3C); // Red points
    private Color gridColor = new Color(0xEC, 0xF0, 0xF1); // Light grey grid
    private Color axisColor = Color.DARK_GRAY;
    private int padding = 25;
    private int labelPadding = 20;

    public GraphPanel() {
        this(new ArrayList<>()); // Initialize with empty data
        setPreferredSize(new Dimension(400, 200)); // Default size
    }

    public GraphPanel(List<Double> dataPoints) {
        this.dataPoints = dataPoints;
        setBackground(Color.WHITE);
    }

    public void setDataPoints(List<Double> dataPoints) {
        this.dataPoints = (dataPoints != null) ? new ArrayList<>(dataPoints) : new ArrayList<>();
        repaint(); // Redraw the panel when data changes
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        if (dataPoints == null || dataPoints.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.setFont(new Font("Arial", Font.ITALIC, 12));
            String msg = "No data available for graph";
            FontMetrics fm = g2.getFontMetrics();
            int msgWidth = fm.stringWidth(msg);
            int msgHeight = fm.getHeight();
            g2.drawString(msg, (width - msgWidth) / 2, (height - msgHeight) / 2 + fm.getAscent());
            return;
        }

        double minDataValue = Collections.min(dataPoints);
        double maxDataValue = Collections.max(dataPoints);
        double dataRange = maxDataValue - minDataValue;
        if (dataRange == 0) {
            dataRange = 1; // Avoid division by zero if all points are the same
        }
        // Calculate scaling factors
        double xScale = ((double) width - 2 * padding - labelPadding) / (dataPoints.size() - 1);
        double yScale = ((double) height - 2 * padding - labelPadding) / dataRange;

        // --- Draw Grid Lines and Labels ---
        g2.setColor(gridColor);
        // Horizontal grid lines (adjust number based on height/range)
        int numYDivisions = 5;
        for (int i = 0; i <= numYDivisions; i++) {
            int y = height - padding - labelPadding - i * (height - 2 * padding - labelPadding) / numYDivisions;
            g2.drawLine(padding + labelPadding, y, width - padding, y);
            // Y-axis labels
            g2.setColor(axisColor);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            double value = minDataValue + (maxDataValue - minDataValue) * i / numYDivisions;
            String yLabel = String.format("%.1f", value);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(yLabel, padding + labelPadding - fm.stringWidth(yLabel) - 5, y + fm.getAscent() / 2);
            g2.setColor(gridColor); // Switch back to grid color
        }

        // Vertical grid lines (adjust based on number of points/width)
        int numXDivisions = Math.min(dataPoints.size() - 1, 10); // Max 10 vertical lines
        if (numXDivisions > 0) {
            for (int i = 0; i <= numXDivisions; i++) {
                int x = padding + labelPadding + i * (width - 2 * padding - labelPadding) / numXDivisions;
                g2.drawLine(x, height - padding - labelPadding, x, padding);
                // X-axis labels (optional, could represent time/index)
                // g2.setColor(axisColor);
                // String xLabel = ... ;
                // g2.drawString(xLabel, x - fm.stringWidth(xLabel) / 2, height - padding - labelPadding + fm.getAscent() + 5);
                // g2.setColor(gridColor);
            }
        }

        // --- Draw Axes ---
        g2.setColor(axisColor);
        // Y-axis
        g2.drawLine(padding + labelPadding, height - padding - labelPadding, padding + labelPadding, padding);
        // X-axis
        g2.drawLine(padding + labelPadding, height - padding - labelPadding, width - padding, height - padding - labelPadding);

        // --- Plot Data Points and Lines ---
        g2.setColor(lineColor);
        g2.setStroke(new BasicStroke(2f));
        List<Point> graphPoints = new ArrayList<>();
        for (int i = 0; i < dataPoints.size(); i++) {
            int x1 = (int) (i * xScale + padding + labelPadding);
            int y1 = (int) ((maxDataValue - dataPoints.get(i)) * yScale + padding);
            graphPoints.add(new Point(x1, y1));
        }

        // Draw lines between points
        for (int i = 0; i < graphPoints.size() - 1; i++) {
            int x1 = graphPoints.get(i).x;
            int y1 = graphPoints.get(i).y;
            int x2 = graphPoints.get(i + 1).x;
            int y2 = graphPoints.get(i + 1).y;
            g2.drawLine(x1, y1, x2, y2);
        }

        // Draw points
        g2.setColor(pointColor);
        int pointSize = 6;
        for (Point point : graphPoints) {
            int x = point.x - pointSize / 2;
            int y = point.y - pointSize / 2;
            g2.fillOval(x, y, pointSize, pointSize);
        }
    }

    // Example usage (can be removed later)
    public static void main(String[] args) {
        JFrame frame = new JFrame("Graph Panel Test");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 300);

        List<Double> sampleData = List.of(10.0, 15.5, 12.0, 18.0, 16.5, 22.0, 20.0);
        GraphPanel graphPanel = new GraphPanel(sampleData);

        frame.add(graphPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
