package tokyo.northside.omegat.dlt;

import org.omegat.core.Core;
import org.omegat.util.OStrings;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.util.ResourceBundle;

public class DLTranslator {

    public static final ResourceBundle BUNDLE =
            ResourceBundle.getBundle("tokyo/northside/omegat/dlt/DLTranslatorBundle");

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
        Core.registerMachineTranslationClass(DLTranslator_m2m100.class);
        Core.registerMachineTranslationClass(DLTranslator_mBart50.class);
        Core.registerMachineTranslationClass(DLTranslator_nllb200.class);
    }

    /**
     * Unregister plugin.
     * Currently not supported.
     */
    @SuppressWarnings("unused")
    public static void unloadPlugins() {}
}
