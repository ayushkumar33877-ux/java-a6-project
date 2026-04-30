import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class DiskSchedulingSimulator extends JFrame {

    private JTextField requestField, headField, diskSizeField;
    private JComboBox<String> algorithmBox;
    private JTextArea outputArea;
    private GraphPanel graphPanel;

    public DiskSchedulingSimulator() {
        setTitle("Disk Scheduling Simulator");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top Panel
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        inputPanel.add(new JLabel("Disk Requests (comma separated):"));
        requestField = new JTextField("98,183,37,122,14,124,65,67");
        inputPanel.add(requestField);

        inputPanel.add(new JLabel("Initial Head Position:"));
        headField = new JTextField("53");
        inputPanel.add(headField);

        inputPanel.add(new JLabel("Disk Size:"));
        diskSizeField = new JTextField("200");
        inputPanel.add(diskSizeField);

        inputPanel.add(new JLabel("Algorithm:"));
        String[] algorithms = {"FCFS", "SSTF", "SCAN", "C-SCAN", "LOOK", "C-LOOK"};
        algorithmBox = new JComboBox<>(algorithms);
        inputPanel.add(algorithmBox);

        JButton simulateBtn = new JButton("Simulate");
        inputPanel.add(simulateBtn);

        add(inputPanel, BorderLayout.NORTH);

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.WEST);

        // Graph Panel
        graphPanel = new GraphPanel();
        add(graphPanel, BorderLayout.CENTER);

        simulateBtn.addActionListener(e -> simulate());

        setVisible(true);
    }

    private void simulate() {
        try {
            String[] parts = requestField.getText().split(",");
            List<Integer> requests = new ArrayList<>();
            for (String p : parts) {
                requests.add(Integer.parseInt(p.trim()));
            }

            int head = Integer.parseInt(headField.getText());
            int diskSize = Integer.parseInt(diskSizeField.getText());
            String algo = (String) algorithmBox.getSelectedItem();

            List<Integer> sequence = new ArrayList<>();
            int seekTime = 0;

            switch (algo) {
                case "FCFS":
                    sequence = fcfs(requests, head);
                    break;
                case "SSTF":
                    sequence = sstf(requests, head);
                    break;
                case "SCAN":
                    sequence = scan(requests, head, diskSize);
                    break;
                case "C-SCAN":
                    sequence = cscan(requests, head, diskSize);
                    break;
                case "LOOK":
                    sequence = look(requests, head);
                    break;
                case "C-LOOK":
                    sequence = clook(requests, head);
                    break;
            }

            seekTime = calculateSeekTime(sequence);

            outputArea.setText("Order: " + sequence + "\nTotal Seek Time: " + seekTime);

            graphPanel.setSequence(sequence);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid Input!");
        }
    }

    private int calculateSeekTime(List<Integer> seq) {
        int total = 0;
        for (int i = 1; i < seq.size(); i++) {
            total += Math.abs(seq.get(i) - seq.get(i - 1));
        }
        return total;
    }

    private List<Integer> fcfs(List<Integer> req, int head) {
        List<Integer> seq = new ArrayList<>();
        seq.add(head);
        seq.addAll(req);
        return seq;
    }

    private List<Integer> sstf(List<Integer> req, int head) {
        List<Integer> seq = new ArrayList<>();
        List<Integer> remaining = new ArrayList<>(req);
        seq.add(head);

        int current = head;

        while (!remaining.isEmpty()) {
            int closest = remaining.get(0);
            for (int r : remaining) {
                if (Math.abs(r - current) < Math.abs(closest - current)) {
                    closest = r;
                }
            }
            seq.add(closest);
            remaining.remove(Integer.valueOf(closest));
            current = closest;
        }
        return seq;
    }

    private List<Integer> scan(List<Integer> req, int head, int diskSize) {
        List<Integer> seq = new ArrayList<>();
        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();

        for (int r : req) {
            if (r < head) left.add(r);
            else right.add(r);
        }

        Collections.sort(left);
        Collections.sort(right);

        seq.add(head);
        seq.addAll(right);
        seq.add(diskSize - 1);
        Collections.reverse(left);
        seq.addAll(left);

        return seq;
    }

    private List<Integer> cscan(List<Integer> req, int head, int diskSize) {
        List<Integer> seq = new ArrayList<>();
        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();

        for (int r : req) {
            if (r < head) left.add(r);
            else right.add(r);
        }

        Collections.sort(left);
        Collections.sort(right);

        seq.add(head);
        seq.addAll(right);
        seq.add(diskSize - 1);
        seq.add(0);
        seq.addAll(left);

        return seq;
    }

    private List<Integer> look(List<Integer> req, int head) {
        List<Integer> seq = new ArrayList<>();
        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();

        for (int r : req) {
            if (r < head) left.add(r);
            else right.add(r);
        }

        Collections.sort(left);
        Collections.sort(right);

        seq.add(head);
        seq.addAll(right);
        Collections.reverse(left);
        seq.addAll(left);

        return seq;
    }

    private List<Integer> clook(List<Integer> req, int head) {
        List<Integer> seq = new ArrayList<>();
        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();

        for (int r : req) {
            if (r < head) left.add(r);
            else right.add(r);
        }

        Collections.sort(left);
        Collections.sort(right);

        seq.add(head);
        seq.addAll(right);
        seq.addAll(left);

        return seq;
    }

    // Graph Panel
    class GraphPanel extends JPanel {
        private List<Integer> sequence = new ArrayList<>();

        public void setSequence(List<Integer> seq) {
            this.sequence = seq;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (sequence == null || sequence.size() < 2) return;

            int width = getWidth();
            int height = getHeight();

            int max = Collections.max(sequence);

            for (int i = 0; i < sequence.size() - 1; i++) {
                int x1 = (sequence.get(i) * width) / max;
                int x2 = (sequence.get(i + 1) * width) / max;
                int y1 = (i * height) / sequence.size();
                int y2 = ((i + 1) * height) / sequence.size();

                g.drawLine(x1, y1, x2, y2);
                g.drawString(sequence.get(i).toString(), x1, y1);
            }
        }
    }

    public static void main(String[] args) {
        new DiskSchedulingSimulator();
    }
}