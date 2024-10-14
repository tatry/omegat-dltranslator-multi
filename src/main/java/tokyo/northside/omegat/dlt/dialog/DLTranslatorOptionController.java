package tokyo.northside.omegat.dlt.dialog;

import tokyo.northside.omegat.dlt.DLTranslatorOption;

import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import static javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE;

public final class DLTranslatorOptionController {

    private DLTranslatorOptionController(){}

    public static void show(Window parent, DLTranslatorOption option) {
        DLTranslatorOptionDialog dialog = new DLTranslatorOptionDialog(parent);
        dialog.setModal(true);
        dialog.okButton.addActionListener(e -> {
            setOptions(dialog, option);
            dialog.dispose();
        });
        dialog.cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dialog.dispose();
            }
        });
        dialog.contentPanel.registerKeyboardAction(e -> {},
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

        if (option.getModelName().equals(DLTranslatorOption.M2M100_MODEL)) {
            dialog.m2m100ModelButton.setSelected(true);
        } else {
            dialog.mbart50ModelButton.setSelected(true);
        }
        dialog.pack();
        dialog.setVisible(true);
    }

    private static void setOptions(DLTranslatorOptionDialog dialog, DLTranslatorOption option) {
        if (dialog.m2m100ModelButton.isSelected()) {
            option.setModelName(DLTranslatorOption.M2M100_MODEL);
        } else {
            option.setModelName(DLTranslatorOption.MBART50_MODEL);
        }
    }
}
