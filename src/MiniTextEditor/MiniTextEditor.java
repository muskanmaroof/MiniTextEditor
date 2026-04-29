package MiniTextEditor;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.text.*;
import java.io.*; // Added for File Handling
import java.nio.file.*; // Added for Path logic

public class MiniTextEditor extends JFrame {

    // ── Colors ──────────────────────────────────────
    private static final Color C_BG = new Color(15, 20, 30);
    private static final Color C_TOP = new Color(20, 26, 38);
    private static final Color C_SIDE = new Color(17, 23, 35);
    private static final Color C_EDIT = new Color(24, 31, 44);
    private static final Color C_LNUM = new Color(16, 22, 33);
    private static final Color C_FIELD = new Color(28, 37, 54);
    private static final Color C_BOR = new Color(42, 60, 85);
    private static final Color C_TEXT = new Color(210, 220, 235);
    private static final Color C_DIM = new Color(80, 100, 125);
    private static final Color C_LBL = new Color(88, 118, 152);
    private static final Color C_TBTN = new Color(26, 36, 54);
    private static final Color C_TBTN_H = new Color(40, 56, 80);
    private static final Color C_CYAN = new Color(0, 210, 255);
    private static final Color C_GREEN = new Color(0, 200, 105);
    private static final Color C_YELLOW = new Color(255, 190, 0);
    private static final Color C_RED = new Color(218, 52, 72);
    private static final Color C_PINK = new Color(255, 85, 170);

    // ── Fonts ────────────────────────────────────────
    private static final Font F_MAIN = new Font("Courier New", Font.BOLD, 12);
    private static final Font F_EDIT = new Font("Courier New", Font.PLAIN, 14);
    private static final Font F_SM = new Font("Courier New", Font.BOLD, 10);
    private static final Font F_RB = new Font("Courier New", Font.BOLD, 12);
    private static final Font F_BTN = new Font("Courier New", Font.BOLD, 13);
    private static final Font F_STAT = new Font("Courier New", Font.BOLD, 11);

    // ── Placeholder text ─────────────────────────────
    private static final String PH_EDIT = "// Start typing your text here...";

    // ── Components ───────────────────────────────────
    private JTextArea editor;
    private JRadioButton rbTxt, rbBin;
    private JLabel lblMode, lblStatus;
    private JLabel lblChars, lblWords, lblLines, lblFmt;
    private JTextField nameField;
    private JLabel namePlaceholder;

    public MiniTextEditor() {
        setTitle("MINI TEXT EDITOR v1.0");
        setSize(900, 580);
        setMinimumSize(new Dimension(750, 480));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG);
        setLayout(new BorderLayout(0, 0));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildEditor(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_TOP);
        bar.setPreferredSize(new Dimension(0, 44));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_BOR));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 15));
        left.setOpaque(false);
        left.add(dot(new Color(255, 96, 88)));
        left.add(dot(new Color(255, 190, 46)));
        left.add(dot(new Color(40, 202, 65)));
        JLabel ttl = new JLabel("   MINI TEXT EDITOR v1.0");
        ttl.setFont(F_MAIN);
        ttl.setForeground(C_TEXT);
        left.add(ttl);

        JPanel tb = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 8));
        tb.setOpaque(false);
        for (String s : new String[]{"UNDO", "REDO", "CUT", "COPY", "PASTE", "SELECT ALL", "WORD COUNT"}) {
            tb.add(buildTBtn(s));
        }

        lblMode = new JLabel("MODE: TXT   ");
        lblMode.setFont(F_MAIN);
        lblMode.setForeground(C_CYAN);

        bar.add(left, BorderLayout.WEST);
        bar.add(tb, BorderLayout.CENTER);
        bar.add(lblMode, BorderLayout.EAST);
        return bar;
    }

    private JLabel dot(Color c) {
        JLabel d = new JLabel();
        d.setOpaque(true);
        d.setBackground(c);
        d.setPreferredSize(new Dimension(13, 13));
        d.setBorder(BorderFactory.createLineBorder(c.darker(), 1));
        return d;
    }

    private JButton buildTBtn(final String name) {
        JButton b = new JButton(name);
        b.setFont(F_SM);
        b.setForeground(C_TEXT);
        b.setBackground(C_TBTN);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BOR, 1),
                BorderFactory.createEmptyBorder(4, 9, 4, 9)));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(C_TBTN_H);
                b.setForeground(C_CYAN);
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(C_TBTN);
                b.setForeground(C_TEXT);
            }
        });
        b.addActionListener(e -> doToolbar(name));
        return b;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(C_SIDE);
        side.setPreferredSize(new Dimension(225, 0));
        side.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, C_BOR),
                BorderFactory.createEmptyBorder(16, 14, 14, 14)));

        side.add(secLabel("FILE NAME"));
        side.add(Box.createVerticalStrut(7));

        JLayeredPane layered = new JLayeredPane();
        layered.setPreferredSize(new Dimension(197, 38));
        layered.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        layered.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new JTextField();
        nameField.setDocument(new PlainDocument());
        nameField.setText("");
        nameField.setFont(F_EDIT);
        nameField.setForeground(C_TEXT);
        nameField.setBackground(C_FIELD);
        nameField.setCaretColor(C_CYAN);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BOR, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        nameField.setBounds(0, 0, 197, 38);

        namePlaceholder = new JLabel("e.g. document");
        namePlaceholder.setFont(F_EDIT);
        namePlaceholder.setForeground(C_DIM);
        namePlaceholder.setOpaque(false);
        namePlaceholder.setBounds(12, 0, 180, 38);
        namePlaceholder.setVisible(true);

        layered.add(nameField, JLayeredPane.DEFAULT_LAYER);
        layered.add(namePlaceholder, JLayeredPane.PALETTE_LAYER);

        nameField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                updatePlaceholder();
            }

            public void removeUpdate(DocumentEvent e) {
                updatePlaceholder();
            }

            public void changedUpdate(DocumentEvent e) {
                updatePlaceholder();
            }

            private void updatePlaceholder() {
                namePlaceholder.setVisible(nameField.getText().isEmpty());
            }
        });

        nameField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                nameField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(C_CYAN, 1),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            }

            public void focusLost(FocusEvent e) {
                nameField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(C_BOR, 1),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            }
        });

        side.add(layered);
        side.add(Box.createVerticalStrut(20));

        side.add(secLabel("FORMAT"));
        side.add(Box.createVerticalStrut(9));

        ButtonGroup grp = new ButtonGroup();
        rbTxt = buildRadio("Text File", grp);
        rbBin = buildRadio("Binary File", grp);
        rbTxt.setSelected(true);
        rbTxt.addItemListener(e -> syncMode());
        rbBin.addItemListener(e -> syncMode());

        side.add(radioRow(rbTxt, ".txt", C_CYAN));
        side.add(Box.createVerticalStrut(7));
        side.add(radioRow(rbBin, ".bin", C_PINK));
        side.add(Box.createVerticalStrut(20));

        side.add(secLabel("OPERATIONS"));
        side.add(Box.createVerticalStrut(9));

        side.add(opButton("SAVE", C_CYAN, e -> doSave()));
        side.add(Box.createVerticalStrut(8));
        side.add(opButton("OPEN", C_GREEN, e -> doOpen()));
        side.add(Box.createVerticalStrut(8));
        side.add(opButton("EDIT", C_YELLOW, e -> doEdit()));
        side.add(Box.createVerticalStrut(8));
        side.add(opButton("CLEAR", C_RED, e -> doClear()));
        side.add(Box.createVerticalGlue());
        return side;
    }

    private JLabel secLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_SM);
        l.setForeground(C_LBL);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JRadioButton buildRadio(String text, ButtonGroup grp) {
        JRadioButton rb = new JRadioButton(text);
        rb.setFont(F_RB);
        rb.setForeground(C_TEXT);
        rb.setBackground(C_FIELD);
        rb.setOpaque(true);
        rb.setFocusPainted(false);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        grp.add(rb);
        return rb;
    }

    private JPanel radioRow(JRadioButton rb, String badge, Color accent) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(C_FIELD);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BOR, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        row.add(rb, BorderLayout.CENTER);

        JLabel bl = new JLabel(badge);
        bl.setFont(F_SM);
        bl.setForeground(accent);
        bl.setBackground(new Color(cap(accent.getRed() / 5), cap(accent.getGreen() / 5), cap(accent.getBlue() / 5)));
        bl.setOpaque(true);
        bl.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        row.add(bl, BorderLayout.EAST);

        final Color hov = new Color(36, 52, 76);
        MouseAdapter ma = new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                row.setBackground(hov);
                rb.setBackground(hov);
            }

            public void mouseExited(MouseEvent e) {
                row.setBackground(C_FIELD);
                rb.setBackground(C_FIELD);
            }
        };
        row.addMouseListener(ma);
        rb.addMouseListener(ma);
        return row;
    }

    private JButton opButton(String text, final Color ac, ActionListener al) {
        final Color bgN = new Color(cap(ac.getRed() / 7), cap(ac.getGreen() / 7), cap(ac.getBlue() / 7));
        final Color bgH = new Color(cap(ac.getRed() / 3), cap(ac.getGreen() / 3), cap(ac.getBlue() / 3));
        final Color bd = new Color(cap(ac.getRed() / 2), cap(ac.getGreen() / 2), cap(ac.getBlue() / 2));

        JButton b = new JButton(text);
        b.setFont(F_BTN);
        b.setForeground(ac);
        b.setBackground(bgN);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bd, 1),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)));
        b.addActionListener(al);
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(bgH);
                b.setForeground(Color.WHITE);
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(bgN);
                b.setForeground(ac);
            }
        });
        return b;
    }

    private JPanel buildEditor() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(C_EDIT);

        editor = new JTextArea(PH_EDIT);
        editor.setFont(F_EDIT);
        editor.setBackground(C_EDIT);
        editor.setForeground(C_DIM);
        editor.setCaretColor(C_CYAN);
        editor.setSelectionColor(new Color(0, 115, 175, 120));
        editor.setSelectedTextColor(Color.WHITE);
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        editor.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        editor.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (editor.getText().equals(PH_EDIT)) {
                    editor.setText("");
                    editor.setForeground(C_TEXT);
                }
            }

            public void focusLost(FocusEvent e) {
                if (editor.getText().trim().isEmpty()) {
                    editor.setText(PH_EDIT);
                    editor.setForeground(C_DIM);
                }
            }
        });

        editor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                updateStats();
                repaintLines();
            }

            public void removeUpdate(DocumentEvent e) {
                updateStats();
                repaintLines();
            }

            public void changedUpdate(DocumentEvent e) {
                updateStats();
                repaintLines();
            }
        });

        final JPanel linePanel = new JPanel() {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setFont(new Font("Courier New", Font.PLAIN, 14));
                g.setColor(new Color(68, 98, 132));
                FontMetrics fm = g.getFontMetrics();
                int lh = fm.getHeight();
                int y = editor.getInsets().top + fm.getAscent() + 10;
                int count = Math.max(1, editor.getLineCount());
                for (int i = 1; i <= count; i++) {
                    String n = String.valueOf(i);
                    g.drawString(n, getWidth() - fm.stringWidth(n) - 5, y);
                    y += lh;
                }
            }
        };
        linePanel.setBackground(C_LNUM);
        linePanel.setPreferredSize(new Dimension(40, 0));
        editor.putClientProperty("lp", linePanel);

        JScrollPane sc = new JScrollPane(editor);
        sc.setRowHeaderView(linePanel);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getVerticalScrollBar().setUI(new DarkScrollBar());

        panel.add(sc, BorderLayout.CENTER);
        return panel;
    }

    private void repaintLines() {
        Object lp = editor.getClientProperty("lp");
        if (lp instanceof JPanel) {
            ((JPanel) lp).repaint();
        }
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_CYAN);
        bar.setPreferredSize(new Dimension(0, 28));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 4));
        left.setOpaque(false);

        lblChars = sLbl("CHARS: 0");
        lblWords = sLbl("WORDS: 0");
        lblLines = sLbl("LINES: 1");
        lblFmt = sLbl("FORMAT: TXT");

        left.add(lblChars);
        left.add(pipe());
        left.add(lblWords);
        left.add(pipe());
        left.add(lblLines);
        left.add(pipe());
        left.add(lblFmt);

        lblStatus = new JLabel("READY  ");
        lblStatus.setFont(F_STAT);
        lblStatus.setForeground(new Color(10, 15, 25));

        bar.add(left, BorderLayout.WEST);
        bar.add(lblStatus, BorderLayout.EAST);
        return bar;
    }

    private JLabel sLbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(F_STAT);
        l.setForeground(new Color(10, 15, 25));
        return l;
    }

    private JLabel pipe() {
        JLabel l = new JLabel("|");
        l.setFont(F_STAT);
        l.setForeground(new Color(0, 0, 0, 45));
        return l;
    }

    private void doOpen() {
        String name = nameField.getText().trim();
        File file = new File(name);

        // DEBUG LINE: Print this to your console (Output window)
        System.out.println("Looking for file at: " + file.getAbsolutePath());

        if (!file.exists()) {
            showError("File not found at: " + file.getAbsolutePath());
            return;
        }

        if (name.isEmpty()) {
            showError("Enter a file name to open.");
            return;
        }

        try {
            StringBuilder contentBuilder = new StringBuilder();
            if (name.toLowerCase().endsWith(".bin")) {
                try (DataInputStream dis = new DataInputStream(new FileInputStream(file))) {
                    contentBuilder.append(dis.readUTF());
                }
                rbBin.setSelected(true);
            } else {
                // Use StandardCharsets to ensure special characters aren't corrupted
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    boolean firstLine = true;
                    while ((line = reader.readLine()) != null) {
                        if (!firstLine) {
                            contentBuilder.append("\n");
                        }
                        contentBuilder.append(line);
                        firstLine = false;
                    }
                }
                rbTxt.setSelected(true);
            }

            // 1. Set the text (this replaces the placeholder)
            editor.setText(contentBuilder.toString());
            editor.setForeground(C_TEXT);

            // 2. Move cursor to the end so you can start typing after the old content
            editor.setCaretPosition(editor.getDocument().getLength());

            JOptionPane.showMessageDialog(this,
                    "File '" + name + "' loaded. You can now edit the existing content.",
                    "Open Successful", JOptionPane.INFORMATION_MESSAGE);

            setStatus("Opened: " + name);
            updateStats();
            syncMode(); // Update the UI labels
        } catch (IOException ex) {
            showError("Open failed: " + ex.getMessage());
        }
    }

    private void doSave() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Please enter a file name.");
            return;
        }

        // Determine extension based on radio button
        String ext = rbTxt.isSelected() ? ".txt" : ".bin";
        if (!name.toLowerCase().endsWith(ext)) {
            name += ext;
        }

        File file = new File(name);

        // --- NEW LOGIC: PREVENT OVERWRITING ---
        if (file.exists()) {
            JOptionPane.showMessageDialog(this,
                    "A file with the name '" + name + "' already exists.\nPlease choose another name to avoid overwriting your data.",
                    "File Already Exists",
                    JOptionPane.WARNING_MESSAGE);
            return; // Stop the saving process here
        }
        // --------------------------------------

        String content = editor.getText().equals(PH_EDIT) ? "" : editor.getText();

        try {
            if (rbTxt.isSelected()) {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                    writer.write(content);
                }
            } else {
                try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(file))) {
                    dos.writeUTF(content);
                }
            }

            JOptionPane.showMessageDialog(this, "File '" + name + "' saved successfully!",
                    "Save Successful", JOptionPane.INFORMATION_MESSAGE);

            setStatus("Saved: " + name);
        } catch (IOException ex) {
            showError("Save failed: " + ex.getMessage());
        }
    }

    private void doEdit() {
        // 1. Check if the editor is empty or just showing the placeholder
        if (editor.getText().equals(PH_EDIT)) {
            editor.setText(""); // Clear placeholder for a fresh start
            editor.setForeground(C_TEXT); // Change color from dim to bright text
        }

        // 2. Direct the keyboard focus to the text area
        editor.requestFocusInWindow();

        // 3. Move the cursor to the very end of the existing text 
        // This prevents the user from accidentally typing over old data
        editor.setCaretPosition(editor.getDocument().getLength());

        // 4. Show the confirmation popup
        JOptionPane.showMessageDialog(this,
                "Editor is now active. You can edit the existing content below.",
                "Edit Mode Enabled", JOptionPane.INFORMATION_MESSAGE);

        setStatus("Editing Mode Active");
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
        setStatus("Error occurred.");
    }

    private void doClear() {
        editor.setText(PH_EDIT);
        editor.setForeground(C_DIM);
        nameField.setText("");
        setStatus("Cleared");
        updateStats();
    }

    private void doToolbar(String cmd) {
        boolean ph = editor.getText().equals(PH_EDIT);
        switch (cmd) {
            case "CUT":
                if (!ph) {
                    editor.cut();
                }
                break;
            case "COPY":
                if (!ph) {
                    editor.copy();
                }
                break;
            case "PASTE":
                if (ph) {
                    editor.setText("");
                    editor.setForeground(C_TEXT);
                }
                editor.paste();
                break;
            case "SELECT ALL":
                if (!ph) {
                    editor.selectAll();
                }
                break;
            case "WORD COUNT":
                String t = ph ? "" : editor.getText().trim();
                int words = t.isEmpty() ? 0 : t.split("\\s+").length;
                JOptionPane.showMessageDialog(this, "Words: " + words + "\nChars: " + t.length(), "Count", 1);
                break;
        }
    }

    private void syncMode() {
        boolean txt = rbTxt.isSelected();
        lblMode.setText(txt ? "MODE: TXT   " : "MODE: BIN   ");
        lblFmt.setText(txt ? "FORMAT: TXT" : "FORMAT: BIN");
    }

    private void updateStats() {
        boolean ph = editor.getText().equals(PH_EDIT);
        String t = ph ? "" : editor.getText();
        lblChars.setText("CHARS: " + t.length());
        lblWords.setText("WORDS: " + (t.trim().isEmpty() ? 0 : t.trim().split("\\s+").length));
        lblLines.setText("LINES: " + Math.max(1, editor.getLineCount()));
    }

    private void setStatus(String msg) {
        lblStatus.setText(msg + "  ");
    }

    private static int cap(int v) {
        return Math.max(0, Math.min(255, v));
    }

    static class DarkScrollBar extends javax.swing.plaf.basic.BasicScrollBarUI {

        protected void configureScrollBarColors() {
            thumbColor = new Color(44, 68, 95);
            trackColor = new Color(18, 24, 35);
        }

        protected JButton createDecreaseButton(int o) {
            return nb();
        }

        protected JButton createIncreaseButton(int o) {
            return nb();
        }

        private JButton nb() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }

        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MiniTextEditor().setVisible(true);
        });
    }
}
