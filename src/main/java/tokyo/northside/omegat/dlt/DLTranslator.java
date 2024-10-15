package tokyo.northside.omegat.dlt;

import org.omegat.core.Core;
import org.omegat.core.machinetranslators.BaseCachedTranslate;
import org.omegat.gui.exttrans.IMachineTranslation;
import org.omegat.gui.exttrans.MTConfigDialog;
import org.omegat.util.HttpConnectionUtils;
import org.omegat.util.Language;
import org.omegat.util.OStrings;
import org.omegat.util.Preferences;

import java.awt.*;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.util.Collections;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;

import javax.swing.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class DLTranslator extends BaseCachedTranslate implements IMachineTranslation {

    private static final String OPTION_DLTRANSLATOR_MODEL = "dltranslator_model";
    private static final String OPTION_DLTRANSLATOR_PORT = "dltranslator_port";
    protected static final String ALLOW_DL_TRANSLATOR = "allow_dltranslator";
    private static final String MBART50 = "mbart50";
    private static final String M2M100 = "m2m100";

    private static final String BASE_URL = "http://localhost:";
    private static final String DEFAULT_PORT = "8000";
    private static final String API_VERSION = "/v1/";
    private static final String TRANSLATE_METHOD = "/translate";
    private static final String LANGUAGECODE_METHOD = "/codes";
    public static final ResourceBundle BUNDLE =
            ResourceBundle.getBundle("tokyo/northside/omegat/dlt/DLTranslatorBundle");

    private final ObjectMapper mapper;

    /**
     * Register plugin into OmegaT.
     */
    @SuppressWarnings("unused")
    public static void loadPlugins() {
        String requiredVersion = "6.0.0";
        String requiredUpdate = "0";
        try {
            Class<?> clazz = Class.forName("org.omegat.util.VersionChecker");
            Method compareVersions =
                    clazz.getMethod("compareVersions", String.class, String.class, String.class, String.class);
            if ((int) compareVersions.invoke(clazz, OStrings.VERSION, OStrings.UPDATE, requiredVersion, requiredUpdate)
                    < 0) {
                Core.pluginLoadingError(MessageFormat.format(
                        BUNDLE.getString("LOWER_OMEGAT_VERSION"), OStrings.VERSION, requiredVersion));
                return;
            }
        } catch (ClassNotFoundException
                | NoSuchMethodException
                | IllegalAccessException
                | InvocationTargetException e) {
            Core.pluginLoadingError(BUNDLE.getString("UNSUPPORTED_OMEGAT_VERSION"));
            return;
        }
        Core.registerMachineTranslationClass(DLTranslator.class);
    }

    /**
     * Unregister plugin.
     * Currently not supported.
     */
    @SuppressWarnings("unused")
    public static void unloadPlugins() {}

    public DLTranslator() {
        super();
        mapper = new ObjectMapper();
    }

    @Override
    public String getName() {
        return BUNDLE.getString("MT_ENGINE_DLTRANSLATOR");
    }

    @Override
    protected String getPreferenceName() {
        return ALLOW_DL_TRANSLATOR;
    }

    @Override
    public boolean isConfigurable() {
        return true;
    }

    public void showConfigurationUI(Window parent) {
        ButtonGroup group = new ButtonGroup();
        JRadioButton button1 = new JRadioButton(BUNDLE.getString("MT_ENGINE_DLTRANSLATOR_MBART50"));
        JRadioButton button2 = new JRadioButton(BUNDLE.getString("MT_ENGINE_DLTRANSLATOR_M2M100"));
        group.add(button1);
        group.add(button2);
        if (Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_MODEL, M2M100).equals(MBART50)) {
            button1.setSelected(true);
        } else {
            button2.setSelected(true);
        }
        JPanel portPanel = new JPanel(new FlowLayout());
        portPanel.add(new JLabel(BUNDLE.getString("MT_ENGINE_DLTRANSLATOR_PORT")));
        JSpinner spinner = new JSpinner();
        int currentPort = Integer.parseInt(Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_PORT, DEFAULT_PORT));
        spinner.setModel(new SpinnerNumberModel(currentPort, 1024, 65533, 1));
        portPanel.add(spinner);
        MTConfigDialog dialog = new MTConfigDialog(parent, getName()) {
            @Override
            protected void onConfirm() {
                if (button1.isSelected()) {
                    Preferences.setPreference(OPTION_DLTRANSLATOR_MODEL, MBART50);
                } else if (button2.isSelected()) {
                    Preferences.setPreference(OPTION_DLTRANSLATOR_MODEL, M2M100);
                } else {
                    // default
                    Preferences.setPreference(OPTION_DLTRANSLATOR_MODEL, MBART50);
                }
                int portNumber = (int) spinner.getModel().getValue();
                Preferences.setPreference(OPTION_DLTRANSLATOR_PORT, Integer.toString(portNumber));
                Preferences.save();
            }
        };
        dialog.panel.valueField1.setVisible(false);
        dialog.panel.valueField2.setVisible(false);
        dialog.panel.descriptionTextArea.setVisible(false);
        dialog.panel.itemsPanel.add(portPanel);
        dialog.panel.itemsPanel.add(button1);
        dialog.panel.itemsPanel.add(button2);
        dialog.panel.temporaryCheckBox.setVisible(false);
        dialog.show();
    }

    protected synchronized String translate(Language sLang, Language tLang, String text) throws Exception {
        String source = getLanguageCode(sLang);
        String target = getLanguageCode(tLang);
        if (source == null || target == null) {
            return null;
        }
        String json = createJsonRequest(text, source, target);
        String res = HttpConnectionUtils.postJSON(getUrl(TRANSLATE_METHOD), json, Collections.emptyMap());
        return parseTranslation(res);
    }

    protected String parseTranslation(String response) throws JsonProcessingException {
        JsonNode root = mapper.readTree(response);
        JsonNode translations = root.get("translations");
        if (translations == null) {
            return null;
        }
        JsonNode translation = translations.get(0).get("text");
        if (translation == null) {
            return null;
        }
        return translation.asText();
    }

    private String getLanguageCode(Language lang) throws IOException {
        String code = lang.getLanguageCode();
        byte[] res = HttpConnectionUtils.getURLasByteArray(getUrl(LANGUAGECODE_METHOD));
        JsonNode list = mapper.readTree(res);
        if (list.isArray()) {
            int last = list.size();
            for (int i = 0; i < last; i++) {
                String candidate = list.get(i).asText();
                if (candidate.contains(code)) {
                    return candidate;
                }
            }
        }
        // not supported
        return null;
    }

    protected String createJsonRequest(String trText, String sLang, String tLang) throws JsonProcessingException {
        Map<String, Object> param = new TreeMap<>();
        param.put("text", trText);
        param.put("source", sLang);
        param.put("target", tLang);
        return new ObjectMapper().writeValueAsString(param);
    }

    public String getUrl(String method) {
        String modelName = Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_MODEL, M2M100);
        String port = Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_PORT, DEFAULT_PORT);
        return BASE_URL + port + API_VERSION + modelName + method;
    }
}
