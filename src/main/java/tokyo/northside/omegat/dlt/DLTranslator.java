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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Collections;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class DLTranslator extends BaseCachedTranslate implements IMachineTranslation {

    private static final String DEFAULT_MODEL = "mbart50";
    private static final String DEFAULT_BASE_URL = "http://localhost:8000/v1/";
    private static final String TRANSLATE_METHOD = "translate";
    protected static final String ALLOW_DL_TRANSLATOR = "allow_dltranslator";

    private static final ResourceBundle bundle = ResourceBundle.getBundle("DLTranslatorBundle");

    private final ObjectMapper mapper;
    private final String accessPoint;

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
                Core.pluginLoadingError("DLTranslator Plugin cannot be loaded because OmegaT Version "
                        + OStrings.VERSION + " is lower than required version " + requiredVersion);
                return;
            }
        } catch (ClassNotFoundException
                 | NoSuchMethodException
                 | IllegalAccessException
                 | InvocationTargetException e) {
            Core.pluginLoadingError(
                    "DLTranslator cannot be loaded because this OmegaT version is not supported");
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
        accessPoint = DEFAULT_BASE_URL + DEFAULT_MODEL + '/' + TRANSLATE_METHOD;
        mapper = new ObjectMapper();
    }

    public static String getString(String key) {
        return bundle.getString(key);
    }

    @Override
    public String getName() {
        return getString("MT_ENGINE_DLTranslator");
    }

    @Override
    protected String getPreferenceName() {
        return ALLOW_DL_TRANSLATOR;
    }

    protected synchronized String translate(Language sLang, Language tLang, String text) throws Exception {
        String source = sLang.getLanguageCode();
        String target = tLang.getLanguageCode();
        String json = createJsonRequest(text, source, target);
        String res = HttpConnectionUtils.postJSON(accessPoint, json, Collections.emptyMap());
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

    protected String createJsonRequest(String trText, String sLang, String tLang) throws JsonProcessingException {
        Map<String, Object> param = new TreeMap<>();
        param.put("text", trText);
        param.put("source", sLang);
        param.put("target", tLang);
        return new ObjectMapper().writeValueAsString(param);
    }
}
