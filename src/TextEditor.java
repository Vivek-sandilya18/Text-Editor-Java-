import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.border.*;

public class TextEditor extends JFrame {

    private boolean darkMode = true;
    private JTextPane editorPane;
    private JLabel wordCountLabel;

    public TextEditor() {
        setTitle(" Text Editor - Vivek Sharma...");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        

        JPanel topBanner = new JPanel();
        topBanner.setBackground(new Color(45, 60, 90));
        topBanner.setLayout(new GridLayout(2,1)); // 2 rows

        JLabel projectLabel = new JLabel("TEXT EDITOR PROJECT", SwingConstants.CENTER);
        projectLabel.setForeground(Color.WHITE);
        projectLabel.setFont(new Font("Arial Black", Font.BOLD, 88));
        projectLabel.setBorder(new EmptyBorder(20,0,0,0));

        JLabel nameLabel = new JLabel("VIVEK SHARMA", SwingConstants.CENTER);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Arial Black", Font.BOLD, 88));
        nameLabel.setBorder(new EmptyBorder(0,0,20,0));

        topBanner.add(projectLabel);
        topBanner.add(nameLabel);
        getContentPane().add(topBanner, BorderLayout.NORTH);

        // ===================== Toolbar =====================
        JPanel toolPanel = new JPanel();
        toolPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolPanel.setBackground(new Color(230, 230, 230));

        JButton newBtn = createButton("📝 New");
        JButton openBtn = createButton("📂 Open");
        JButton saveBtn = createButton("💾 Save");
        JButton clearBtn = createButton("❌ Clear");
        JButton modeBtn = createButton("🌙 Dark/Light");

        String[] fonts = {"Arial", "Verdana", "Courier New"};
        JComboBox<String> fontBox = new JComboBox<>(fonts);
        fontBox.setFont(new Font("Arial", Font.PLAIN, 14));

        String[] sizes = {"14", "16", "18", "20", "24", "28"};
        JComboBox<String> sizeBox = new JComboBox<>(sizes);
        sizeBox.setFont(new Font("Arial", Font.PLAIN, 14));

        toolPanel.add(newBtn);
        toolPanel.add(openBtn);
        toolPanel.add(saveBtn);
        toolPanel.add(clearBtn);
        toolPanel.add(new JLabel(" Font: "));
        toolPanel.add(fontBox);
        toolPanel.add(new JLabel(" Size: "));
        toolPanel.add(sizeBox);
        toolPanel.add(modeBtn);

        getContentPane().add(toolPanel, BorderLayout.NORTH);

        // ===================== Editor =====================
        editorPane = new JTextPane();
        editorPane.setBackground(new Color(30, 30, 30));
        editorPane.setForeground(Color.WHITE);
        editorPane.setCaretColor(Color.WHITE);
        editorPane.setFont(new Font("Arial", Font.PLAIN, 16));
        JScrollPane scrollPane = new JScrollPane(editorPane);
        scrollPane.setBorder(new LineBorder(new Color(200, 200, 200), 1));

        // Word count
        wordCountLabel = new JLabel("Words: 0");
        wordCountLabel.setBorder(BorderFactory.createEmptyBorder(5,5,5,10));
        wordCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(wordCountLabel, BorderLayout.SOUTH);
        getContentPane().add(centerPanel, BorderLayout.CENTER);

        // ===================== Document Listener =====================
        editorPane.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String text = editorPane.getText().trim();
                int words = text.isEmpty() ? 0 : text.split("\\s+").length;
                wordCountLabel.setText("Words: " + words);
            }
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
        });

        // ===================== Button Actions =====================
        newBtn.addActionListener(e -> editorPane.setText(""));
        clearBtn.addActionListener(e -> editorPane.setText(""));
        saveBtn.addActionListener(e -> saveFile());
        openBtn.addActionListener(e -> openFile());

        // Font & size change
        ActionListener fontSizeListener = e -> editorPane.setFont(
                new Font((String) fontBox.getSelectedItem(),
                        Font.PLAIN,
                        Integer.parseInt((String) sizeBox.getSelectedItem()))
        );
        fontBox.addActionListener(fontSizeListener);
        sizeBox.addActionListener(fontSizeListener);

        // Dark/Light mode toggle
        modeBtn.addActionListener(e -> toggleMode());

        setVisible(true);
    }

    // ===================== Helper Methods =====================
    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setFocusable(false);
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(100, 160, 210));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(70, 130, 180));
            }
        });
        return btn;
    }

    private void toggleMode() {
        if(darkMode) {
            editorPane.setBackground(Color.WHITE);
            editorPane.setForeground(Color.BLACK);
            editorPane.setCaretColor(Color.BLACK);
            darkMode = false;
        } else {
            editorPane.setBackground(new Color(30,30,30));
            editorPane.setForeground(Color.WHITE);
            editorPane.setCaretColor(Color.WHITE);
            darkMode = true;
        }
    }

    private void saveFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        int userSelection = fileChooser.showSaveDialog(this);
        if(userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) {
                writer.write(editorPane.getText());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Open File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        int userSelection = fileChooser.showOpenDialog(this);
        if(userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToOpen = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(fileToOpen))) {
                editorPane.read(reader, null);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error opening file!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ===================== Main =====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TextEditor::new);
    }
}
