package Outputs;

import java.awt.*;
import java.util.*;
import javax.swing.*;

import shared.DiskResult; // Shared interface at result type
import shared.DiskScheduler;

/*
 * Algorithm: Circular LOOK (C-LOOK)
 * Owner: Andrei Benedict Manalad
 * Conventions:
 * Requests are sorted before scheduling.
 * Right follows increasing cylinder numbers.
 * Left follows decreasing cylinder numbers.
 * The head jumps to the other end after the last request.
 * The jump is included in the total head movement.
 * Valid cylinders range from 0 to disk size - 1.
 */


public class CLOOK {

    static JFrame frame = new JFrame("C-LOOK Simulator");
    static DiskScheduler scheduler = new CLOOKAdapter(); //  C-LOOK is used through the shared DiskSCheduler interface

    static JTextField requests = new JTextField();
    static JTextField head = new JTextField();
    static JTextField diskSize = new JTextField("200");

    static JComboBox<String> direction =
        new JComboBox<>(new String[]{"Right", "Left"});

    static JTextArea result = new JTextArea(7, 30);

    static Color green = new Color(200, 217, 184);
    static Color pink = new Color(245, 223, 231);

    static ArrayList<Integer> sequence = new ArrayList<>();

    // Panel para sa head movement graph.
    static JPanel chart = new JPanel() {

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (sequence.size() < 2) {
                return;
            }

            int max = Math.max(Collections.max(sequence), 1);
            int width = getWidth() - 80;
            int height = getHeight() - 70;

            // Draw ung axes ng graph.
            g.setColor(Color.GRAY);

            g.drawLine(40, 25, 40, height + 25);
            g.drawLine(40, height + 25, width + 40, height + 25);

            g.drawString("Cylinder", 5, 15);
            g.drawString("Seek Order",
                getWidth() / 2 - 30, getHeight() - 10);

            int prevX = 0;
            int prevY = 0;

            // Plot ung bawat cylinder.
            for (int i = 0; i < sequence.size(); i++) {

                int x = 40 + (int) ((double) i /
                    (sequence.size() - 1) * width);

                int y = height + 25 -
                    (int) ((double) sequence.get(i) / max * height);

                g.setColor(new Color(100, 140, 90));

                // Connect ung points.
                if (i > 0) {
                    g.drawLine(prevX, prevY, x, y);
                }

                g.fillOval(x - 4, y - 4, 8, 8);

                g.setColor(Color.BLACK);

                g.drawString("" + sequence.get(i), x - 8, y - 10);
                g.drawString("" + i, x - 3, height + 42);

                prevX = x;
                prevY = y;
            }
        }
    };

    public static void main(String[] args) {

        // Main window ng simulator.
        frame.setSize(850, 780);
        frame.setMinimumSize(new Dimension(650, 650));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel(
            "C-LOOK Disk Scheduling", JLabel.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 26));

        panel.add(title, BorderLayout.NORTH);

        // Input fields.
        JPanel inputs = new JPanel(new GridLayout(4, 2, 10, 10));
        inputs.setBackground(Color.WHITE);

        inputs.add(new JLabel("Disk Size:"));
        inputs.add(diskSize);

        inputs.add(new JLabel("Request Queue:"));
        inputs.add(requests);

        inputs.add(new JLabel("Initial Head:"));
        inputs.add(head);

        inputs.add(new JLabel("Direction:"));
        inputs.add(direction);

        // Buttons ng simulator.
        JPanel buttons = new JPanel(new GridLayout(1, 3, 10, 10));

        JButton calculate = new JButton("Calculate");
        JButton sample = new JButton("Load Sample Data");
        JButton reset = new JButton("Reset");

        calculate.setBackground(green);
        sample.setBackground(green);
        reset.setBackground(pink);

        buttons.add(calculate);
        buttons.add(sample);
        buttons.add(reset);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBackground(Color.WHITE);

        top.add(inputs, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBackground(Color.WHITE);

        content.add(top, BorderLayout.NORTH);

        // Dito lalabas ung results.
        result.setEditable(false);
        result.setFont(new Font("Monospaced", Font.PLAIN, 14));
        result.setBackground(new Color(245, 248, 242));

        result.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15));

        result.setLineWrap(true);
        result.setWrapStyleWord(true);

        content.add(new JScrollPane(result), BorderLayout.CENTER);

        // Layout para sa graph.
        chart.setBackground(Color.WHITE);
        chart.setPreferredSize(new Dimension(600, 250));
        chart.setBorder(BorderFactory.createLineBorder(green));

        JPanel bottom = new JPanel(new BorderLayout(5, 10));
        bottom.setBackground(Color.WHITE);

        bottom.add(new JLabel("Head Movement Graph"), BorderLayout.NORTH);
        bottom.add(new JScrollPane(chart), BorderLayout.CENTER);

        content.add(bottom, BorderLayout.SOUTH);
        panel.add(content, BorderLayout.CENTER);

        // Functions ng buttons.
        calculate.addActionListener(e -> calculateCLOOK());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());

        frame.add(panel);
        frame.setVisible(true);
    }

    static void calculateCLOOK() {



        // Added so that the program will always have a fresh start, if merong successful run and after that an error run, it won't display old outputs
            result.setText(""); 
            sequence.clear();

            // Reset the head movement graph.
            chart.setPreferredSize(new Dimension(600, 250));
            chart.revalidate();
            chart.repaint();
        //end



        try {

            int size = Integer.parseInt(diskSize.getText().trim());
            int start = Integer.parseInt(head.getText().trim());

            // Dapat positive ung disk size.
            if (size <= 0) {
                JOptionPane.showMessageDialog(
                    frame, "Disk size must be greater than 0.");
                return;
            }

            // Check kung valid ung initial head.
            if (start < 0 || start >= size) {
                JOptionPane.showMessageDialog(
                    frame, "Initial head input must be between 0 and " + (size - 1));
                return;
            }

            ArrayList<Integer> queue = new ArrayList<>();

            // Kunin at i-check ung requests.
            for (String value : requests.getText().split(",", -1)) {

                int track = Integer.parseInt(value.trim());

                if (track < 0 || track >= size) {
                    JOptionPane.showMessageDialog(
                        frame, "Request Queue input must be between 0 and " + (size - 1));
                    return;
                }

                queue.add(track);
            }

            boolean right = direction.getSelectedIndex() == 0;

            // Tawagin ung separate C-LOOK algorithm.

            /*
            
                        sequence = CLOOKAlgorithm.calculate(queue, start, right);

            long total = CLOOKAlgorithm.totalMovement(sequence);
            
            */

            // Tawagin ung separate C-LOOK algorithm, from the shared interface

                        DiskResult answer = scheduler.schedule(queue, start, size, right);

            sequence = new ArrayList<>(answer.seekSequence());
            long total = answer.totalMovement();









            String seek = "" + start;
            String movement = "";

            // Format lang ng results para sa GUI.
            for (int i = 1; i < sequence.size(); i++) {

                int distance = Math.abs(
                    sequence.get(i) - sequence.get(i - 1));

                if (i > 1) {
                    movement += " + ";
                }

                movement += distance;
                seek += " -> " + sequence.get(i);
            }

            // Display lahat ng results.
            result.setText(
                "Seek Sequence:\n" + seek + "\n\n" +
                "Head Movement: " + movement + "\n" +
                "Total Head Movement: " + total + " tracks\n" +
                String.format("Average Seek Distance: %.2f\n",
                    (double) total / queue.size()) +
                "Requests Serviced: " + queue.size() + "\n" +
                "Disk Size: " + size + "\n" +
                "Direction: " + direction.getSelectedItem()
            );

            // Palawakin ung graph pag maraming requests.
            chart.setPreferredSize(new Dimension(
                Math.max(600, sequence.size() * 45), 250));

            chart.revalidate();
            chart.repaint();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                frame, "Please enter valid whole numbers.");
        }
    }

    static void loadSample() {

        // Sample data na may 25 requests.
        diskSize.setText("200");
        head.setText("50");

        requests.setText(
            "98, 183, 37, 122, 14, 124, 65, 67, 20, 45, " +
            "80, 90, 110, 130, 150, 170, 190, 5, 30, 55, " +
            "75, 100, 140, 160, 180");

        direction.setSelectedIndex(0);

        calculateCLOOK();
    }

    static void reset() {

        // Clear lahat except default disk size.
        diskSize.setText("200");
        requests.setText("");
        head.setText("");

        direction.setSelectedIndex(0);

        result.setText("");
        sequence.clear();

        chart.setPreferredSize(new Dimension(600, 250));

        chart.revalidate();
        chart.repaint();
    }
}


// Dito ung actual C-LOOK logic, separate from GUI.
class CLOOKAlgorithm {

    static ArrayList<Integer> calculate(
        ArrayList<Integer> requests, int head, boolean right) {

        ArrayList<Integer> queue = new ArrayList<>(requests);
        ArrayList<Integer> order = new ArrayList<>();

        // Sort muna ung requests.
        Collections.sort(queue);

        // Reverse pag Left ung direction.
        if (!right) {
            Collections.reverse(queue);
        }

        order.add(head);

        // Unahin ung requests sa selected direction.
        for (int track : queue) {

            if (right && track >= head ||
                !right && track <= head) {

                order.add(track);
            }
        }

        // Jump sa kabilang side para sa remaining requests.
        for (int track : queue) {

            if (right && track < head ||
                !right && track > head) {

                order.add(track);
            }
        }

        return order;
    }

    static long totalMovement(ArrayList<Integer> order) {

        long total = 0;

        // Add lahat ng distance between cylinders.
        for (int i = 1; i < order.size(); i++) {

            total += Math.abs(
                order.get(i) - order.get(i - 1));
        }

        return total;
    }
}