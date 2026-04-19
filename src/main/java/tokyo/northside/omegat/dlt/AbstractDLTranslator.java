package tokyo.northside.omegat.dlt;

import org.omegat.core.machinetranslators.BaseCachedTranslate;
import org.omegat.gui.exttrans.MTConfigDialog;
import org.omegat.util.HttpConnectionUtils;
import org.omegat.util.Language;
import org.omegat.util.Preferences;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public abstract class AbstractDLTranslator extends BaseCachedTranslate {

    protected static final String OPTION_DLTRANSLATOR_SERVER_URL = "dltranslator_server_url";
    protected static final String ALLOW_DL_TRANSLATOR = "allow_dltranslator";

    protected static final String DEFAULT_SERVER_URL = "http://localhost:8000";
    protected static final String API_VERSION = "/v1/";
    protected static final String TRANSLATE_METHOD = "/translate";
    protected static final String LANGUAGECODE_METHOD = "/languages";
    protected static final ResourceBundle BUNDLE =
            ResourceBundle.getBundle("tokyo/northside/omegat/dlt/DLTranslatorBundle");

    protected final ObjectMapper mapper;
    protected JsonNode chached_lang_codes;

    public AbstractDLTranslator() {
        super();
        mapper = new ObjectMapper();
    }

    @Override
    public boolean isConfigurable() {
        return true;
    }

    protected String getServerUrlConfigName() {
        return OPTION_DLTRANSLATOR_SERVER_URL + "_" + getUrlModelName();
    }

    public void showConfigurationUI(Window parent) {
        // only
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
        server_url_edit.setText(Preferences.getPreferenceDefault(getServerUrlConfigName(), DEFAULT_SERVER_URL));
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
                Preferences.setPreference(getServerUrlConfigName(), server_url_edit.getText());
                chached_lang_codes = null; // remove cached codes due to probably changed server
                Preferences.save();
            }
        };
        dialog.panel.valueField1.setVisible(false);
        dialog.panel.valueField2.setVisible(false);
        dialog.panel.descriptionTextArea.setVisible(false);
        dialog.panel.itemsPanel.add(server_url_panel);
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

    protected abstract String getUrlModelName();

    protected String getUrl(String method) {
        String server_url = Preferences.getPreferenceDefault(getServerUrlConfigName(), DEFAULT_SERVER_URL);
        return server_url + API_VERSION + getUrlModelName() + method;
    }

    protected String getLanguageCode(Language lang) throws IOException {
        Locale loc = new Locale(lang.getLanguageCode());
        String langName = loc.getDisplayLanguage(Locale.US);

        if (chached_lang_codes == null) {
            byte[] res = HttpConnectionUtils.getURLasByteArray(getUrl(LANGUAGECODE_METHOD));
            chached_lang_codes = mapper.readTree(res);
        }

        if (chached_lang_codes.isArray()) {
            int last = chached_lang_codes.size();
            for (int i = 0; i < last; i++) {
                String candidate = chached_lang_codes.get(i).asText();
                if (candidate.equalsIgnoreCase(langName)) {
                    System.out.println(candidate);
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
}
