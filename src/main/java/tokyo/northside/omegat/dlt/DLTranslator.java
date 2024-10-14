package tokyo.northside.omegat.dlt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.omegat.core.Core;
import org.omegat.core.machinetranslators.BaseCachedTranslate;
import org.omegat.gui.exttrans.IMachineTranslation;
import org.omegat.util.HttpConnectionUtils;
import org.omegat.util.Language;
import org.omegat.util.OStrings;
import org.omegat.util.Preferences;
import tokyo.northside.omegat.dlt.dialog.DLTranslatorOptionController;

import java.awt.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.util.Map;
import java.util.Collections;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class DLTranslator extends BaseCachedTranslate implements IMachineTranslation {

    private static final String OPTION_DLTRANSLATOR_MODEL = "dltranslator_model";
    private static final String OPTION_DLTRANSLATOR_PORT = "dltranslator_port";

    protected static final String ALLOW_DL_TRANSLATOR = "allow_dltranslator";

    public static final ResourceBundle BUNDLE = ResourceBundle.getBundle(
            "tokyo/northside/omegat/dlt/DLTranslatorBundle");

    private final ObjectMapper mapper;
    private final DLTranslatorOption option;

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
                Core.pluginLoadingError(MessageFormat.format(BUNDLE.getString("LOWER_OMEGAT_VERSION"),
                        OStrings.VERSION, requiredVersion));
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
        enabled = Preferences.isPreferenceDefault(ALLOW_DL_TRANSLATOR, false);
        option = new DLTranslatorOption("8000", Preferences.getPreferenceDefault(OPTION_DLTRANSLATOR_MODEL,
                DLTranslatorOption.MBART50_MODEL));
        mapper = new ObjectMapper();
    }

    @Override
    public String getName() {
        return BUNDLE.getString("MT_ENGINE_DLTranslator");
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
        DLTranslatorOptionController.show(parent, option);
        Preferences.setPreference(OPTION_DLTRANSLATOR_MODEL, option.getModelName());
        Preferences.setPreference(OPTION_DLTRANSLATOR_PORT, option.getPort());
        Preferences.save();
    }

    protected synchronized String translate(Language sLang, Language tLang, String text) throws Exception {
        String source = getLanguageCode(sLang);
        String target = getLanguageCode(tLang);
        String json = createJsonRequest(text, source, target);
        String res = HttpConnectionUtils.postJSON(option.getUrl(), json, Collections.emptyMap());
        JsonNode root = mapper.readTree(res);
        JsonNode translations = root.get(0).get("translations");
        if (translations == null) {
            return null;
        }
        JsonNode translation = translations.get(0).get("text");
        if (translation == null) {
            return null;
        }
        return translation.asText();
    }

    private String getLanguageCode(Language lang) {
        // TODO: Select language String that the model supported and which is
        //  vary on models. There is an API which returns supported languages
        //  https://localhost:8000/v1/<model>/langauges
        return lang.getLanguageCode();
    }

    protected String createJsonRequest(String trText, String sLang, String tLang) throws JsonProcessingException {
        Map<String, Object> param = new TreeMap<>();
        param.put("text", trText);
        param.put("source", sLang);
        param.put("target", tLang);
        return new ObjectMapper().writeValueAsString(param);
    }
}
