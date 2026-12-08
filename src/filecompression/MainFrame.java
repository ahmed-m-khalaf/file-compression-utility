package filecompression;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import javax.swing.*;

/** Lets the user choose files and displays results from the manager. */
public class MainFrame extends JFrame implements CompressionObserver {
    private final CompressionManager manager = CompressionManager.getInstance();
    private final JFileChooser chooser = new JFileChooser();
    private final JLabel fileName = new JLabel("No file selected");
    private final JComboBox<String> formatBox = new JComboBox<>(new String[]{"ZIP", "GZIP"});
    private final JLabel status = new JLabel("Choose a file to begin.");
    private File selectedFile;

    public MainFrame() {
        super("File Compression Utility");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("File Compression Utility");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JButton browse = new JButton("Browse File");
        JButton compress = new JButton("Compress");
        JButton decompress = new JButton("Decompress");

        JPanel options = new JPanel(new GridLayout(2, 1, 0, 6));
        JPanel fileRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fileRow.add(browse);
        fileName.setPreferredSize(new Dimension(350, 24));
        fileRow.add(fileName);
        options.add(fileRow);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionRow.add(new JLabel("Format"));
        actionRow.add(formatBox);
        actionRow.add(compress);
        actionRow.add(decompress);
        options.add(actionRow);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.add(title, BorderLayout.NORTH);
        content.add(options, BorderLayout.CENTER);
        content.add(status, BorderLayout.SOUTH);
        setContentPane(content);

        browse.addActionListener(event -> browseFile());
        compress.addActionListener(event -> runOperation(true));
        decompress.addActionListener(event -> runOperation(false));

        manager.addObserver(this);
        pack();
        setLocationRelativeTo(null);
    }

    private void browseFile() {
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            fileName.setText(selectedFile.getName());
            fileName.setToolTipText(selectedFile.getAbsolutePath());
            String extension = FileTypeFactory.extensionOf(selectedFile);
            if ("zip".equals(extension)) {
                formatBox.setSelectedItem("ZIP");
            } else if ("gz".equals(extension)) {
                formatBox.setSelectedItem("GZIP");
            }
            status.setText("File selected.");
        }
    }

    /** Ask for a destination, then execute the command for the clicked button. */
    private void runOperation(boolean compress) {
        if (selectedFile == null || !selectedFile.isFile()) {
            onStatusChanged("Failed: Browse for an existing file first.");
            return;
        }

        String format = (String) formatBox.getSelectedItem();
        String name = selectedFile.getName();
        if (compress) {
            name += "ZIP".equals(format) ? ".zip" : ".gz";
        } else {
            int dot = name.lastIndexOf('.');
            name = dot > 0 ? name.substring(0, dot) : name + ".out";
        }

        chooser.setSelectedFile(new File(selectedFile.getParentFile(), name));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destination = chooser.getSelectedFile();
        if (destination.exists()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Replace " + destination.getName() + " if the operation succeeds?",
                    "Confirm replacement", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Command command;
        if (compress) {
            command = new CompressCommand(manager, selectedFile, destination, format);
        } else {
            command = new DecompressCommand(manager, selectedFile, destination, format);
        }
        command.execute();
    }

    @Override
    public void onStatusChanged(String message) {
        status.setText(message);
        if (message.startsWith("Failed:")) {
            JOptionPane.showMessageDialog(this, message, "File operation failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
