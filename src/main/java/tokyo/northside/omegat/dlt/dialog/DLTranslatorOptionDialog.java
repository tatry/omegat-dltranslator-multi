package tokyo.northside.omegat.dlt.dialog;

import tokyo.northside.omegat.dlt.DLTranslator;

import javax.swing.*;
import java.awt.*;

public class DLTranslatorOptionDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    JPanel contentPanel = new JPanel();
    JButton okButton = new JButton(getString("OK_BUTTON"));
    JButton cancelButton = new JButton(getString("CANCEL_BUTTON"));
    JRadioButton m2m100ModelButton = new JRadioButton("m2m100");
    JRadioButton mbart50ModelButton = new JRadioButton("mbart50");

    public DLTranslatorOptionDialog(Window parent) {
        initGui();
        setLocationRelativeTo(parent);
    }

    private String getString(String key) {
        return DLTranslator.BUNDLE.getString(key);
    }

    private void initGui() {
        setPreferredSize(new Dimension(200, 200));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        contentPanel.setLayout(new BorderLayout(0, 0));
        JLabel titleLabel = new JLabel(getString("OPTION_TITLE"));
        contentPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        ButtonGroup buttonGroup = new ButtonGroup();
        buttonGroup.add(m2m100ModelButton);
        buttonGroup.add(mbart50ModelButton);
        JPanel selectionPanel = new JPanel();
        selectionPanel.setLayout(new BoxLayout(selectionPanel, BoxLayout.Y_AXIS));
        selectionPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        JTextArea description = new JTextArea(getString("OPTION_DESCRIPTION"));
        description.setEditable(false);
        description.setLineWrap(true);
        description.setBackground(selectionPanel.getBackground());
        description.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        selectionPanel.add(description);
        selectionPanel.add(m2m100ModelButton);
        selectionPanel.add(mbart50ModelButton);
        contentPanel.add(selectionPanel, BorderLayout.CENTER);

        setContentPane(contentPanel);
    }
}
