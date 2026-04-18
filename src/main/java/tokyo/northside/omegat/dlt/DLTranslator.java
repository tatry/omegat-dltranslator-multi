package tokyo.northside.omegat.dlt;

import org.omegat.core.Core;
import org.omegat.core.machinetranslators.BaseCachedTranslate;
import org.omegat.gui.exttrans.IMachineTranslation;
import org.omegat.gui.exttrans.MTConfigDialog;
import org.omegat.util.HttpConnectionUtils;
import org.omegat.util.Language;
import org.omegat.util.OStrings;
import org.omegat.util.Preferences;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;

import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class DLTranslator extends BaseCachedTranslate implements IMachineTranslation {

    private static final String OPTION_DLTRANSLATOR_MODEL = "dltranslator_model";
    private static final String OPTION_DLTRANSLATOR_SERVER_URL = "dltranslator_server_url";
    protected static final String ALLOW_DL_TRANSLATOR = "allow_dltranslator";
    private static final String MBART50 = "mbart50";
    private static final String M2M100 = "m2m100";
    private static final String NLLB200 = "nllb200";

    private static final String DEFAULT_SERVER_URL = "http://localhost:8000";
    private static final String API_VERSION = "/v1/";
    private static final String TRANSLATE_METHOD = "/translate";
    private static final String LANGUAGECODE_METHOD = "/codes";
    public static final ResourceBundle BUNDLE =
            ResourceBundle.getBundle("tokyo/northside/omegat/dlt/DLTranslatorBundle");

    private final ObjectMapper mapper;
    private HashMap<String, JsonNode> chached_lang_codes = new HashMap<String, JsonNode>();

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
        JRadioButton button3 = new JRadioButton(BUNDLE.getString("MT_ENGINE_DLTRANSLATOR_NLLB200"));
        group.add(button1);
        group.add(button2);
        group.add(button3);
        String model_name = Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_MODEL, M2M100);
        if (model_name.equals(MBART50)) {
            button1.setSelected(true);
        } else if (model_name.equals(M2M100)) {
            button2.setSelected(true);
        } else {
            button3.setSelected(true);
        }

        JPanel server_url_panel = new JPanel(new GridBagLayout());
        server_url_panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 15, 0));
        server_url_panel.setAlignmentX(0.0F);
        JLabel url_Label = new JLabel(BUNDLE.getString("MT_ENGINE_DLTRANSLATOR_SERVER_URL"));
        GridBagConstraints gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 5);
        server_url_panel.add(url_Label, gridBagConstraints);

        JTextField server_url_edit = new JTextField();
        server_url_edit.setText(Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_SERVER_URL, DEFAULT_SERVER_URL));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 50;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        url_Label.setLabelFor(server_url_edit);
        server_url_panel.add(server_url_edit, gridBagConstraints);

        MTConfigDialog dialog = new MTConfigDialog(parent, getName()) {
            @Override
            protected void onConfirm() {
                if (button1.isSelected()) {
                    Preferences.setPreference(OPTION_DLTRANSLATOR_MODEL, MBART50);
                } else if (button2.isSelected()) {
                    Preferences.setPreference(OPTION_DLTRANSLATOR_MODEL, M2M100);
                } else if (button3.isSelected()) {
                    Preferences.setPreference(OPTION_DLTRANSLATOR_MODEL, NLLB200);
                } else {
                    // default
                    Preferences.setPreference(OPTION_DLTRANSLATOR_MODEL, MBART50);
                }
                Preferences.setPreference(OPTION_DLTRANSLATOR_SERVER_URL, server_url_edit.getText());
                chached_lang_codes.clear(); // remove cached codes due to probably changed server
                Preferences.save();
            }
        };
        dialog.panel.valueField1.setVisible(false);
        dialog.panel.valueField2.setVisible(false);
        dialog.panel.descriptionTextArea.setVisible(false);
        dialog.panel.itemsPanel.add(server_url_panel);
        dialog.panel.itemsPanel.add(button1);
        dialog.panel.itemsPanel.add(button2);
        dialog.panel.itemsPanel.add(button3);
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
        String modelName = Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_MODEL, M2M100);

        if (!chached_lang_codes.containsKey(modelName)) {
            byte[] res = HttpConnectionUtils.getURLasByteArray(getUrl(LANGUAGECODE_METHOD));
            chached_lang_codes.put(modelName, mapper.readTree(res));
        }

        JsonNode list = chached_lang_codes.get(modelName);
        if (list.isArray()) {
            int last = list.size();

            if (modelName.equals(NLLB200)) {
                // 3 letter lang code
                Locale loc = new Locale(code);
                String code3letter = loc.getISO3Language();
                for (int i = 0; i < last; i++) {
                    String candidate = list.get(i).asText();
                    if (candidate.startsWith(code3letter)) {
                        return candidate;
                    }
                }
            } else {
                // 2 letter lang code
                for (int i = 0; i < last; i++) {
                    String candidate = list.get(i).asText();
                    if (candidate.contains(code)) {
                        return candidate;
                    }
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
        String server_url = Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_SERVER_URL, DEFAULT_SERVER_URL);
        return server_url + API_VERSION + modelName + method;
    }
}
