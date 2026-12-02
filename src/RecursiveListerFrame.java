import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class RecursiveListerFrame extends JFrame {

    private final JTextArea outputArea;
    private final JButton startButton;
    private final JButton quitButton;
    private int fileCount;

    public RecursiveListerFrame() {
        super("Recursive Directory Lister");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(12, 12));
        rootPanel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Title JLabel
        JLabel titleLabel = new JLabel("Recursive File Lister", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        rootPanel.add(titleLabel, BorderLayout.NORTH);

        // JTextArea inside JScrollPane
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        outputArea.setMargin(new Insets(8, 10, 8, 10));
        outputArea.setText("Click \"Start\" and choose a folder to recursively list its files.");

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        rootPanel.add(scrollPane, BorderLayout.CENTER);

        // Action Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        startButton = new JButton("Start");
        startButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        startButton.setPreferredSize(new Dimension(120, 36));

        quitButton = new JButton("Quit");
        quitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        quitButton.setPreferredSize(new Dimension(120, 36));

        startButton.addActionListener(e -> chooseAndListDirectory());
        quitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(startButton);
        buttonPanel.add(quitButton);
        rootPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
    }

    private void chooseAndListDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select a Directory to List");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setCurrentDirectory(new PathWrapper().getStartDir());

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            Path selectedDir = chooser.getSelectedFile().toPath();
            outputArea.setText("");
            fileCount = 0;

            outputArea.append("Selected Directory: " + selectedDir.toAbsolutePath() + "\n");
            outputArea.append("------------------------------------------------------------\n");

            listFilesRecursively(selectedDir);

            outputArea.append("------------------------------------------------------------\n");
            outputArea.append("Total files listed: " + fileCount + "\n");
            outputArea.setCaretPosition(0);
        }
    }

    /**
     * Recursively traverses a directory using java.nio.file.Files.
     * Displays files and recurses into subdirectories.
     */
    private void listFilesRecursively(Path currentDir) {
        if (!Files.exists(currentDir) || !Files.isDirectory(currentDir)) {
            outputArea.append("[Skipped invalid directory] " + currentDir.toAbsolutePath() + "\n");
            return;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(currentDir)) {
            for (Path entry : stream) {
                if (Files.isDirectory(entry)) {
                    listFilesRecursively(entry);
                } else if (Files.isRegularFile(entry)) {
                    outputArea.append(entry.toAbsolutePath().toString() + "\n");
                    fileCount++;
                }
            }
        } catch (IOException | SecurityException ex) {
            outputArea.append("[Access Error: " + ex.getMessage() + "] " + currentDir.toAbsolutePath() + "\n");
        }
    }

    private static final class PathWrapper {
        java.io.File getStartDir() {
            java.io.File current = new java.io.File(".");
            return current.exists() ? current : new java.io.File(System.getProperty("user.home"));
        }
    }
}