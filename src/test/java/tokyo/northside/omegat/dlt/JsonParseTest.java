package tokyo.northside.omegat.dlt;

import org.omegat.util.Preferences;
import org.omegat.util.RuntimePreferences;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JsonParseTest {

    @BeforeAll
    public static void setUp() throws IOException {
        Path tmp = Files.createTempDirectory("omegat");
        RuntimePreferences.setConfigDir(tmp.toString());
        Preferences.init();
    }

    @Test
    public void testParseResult() throws JsonProcessingException {
        String result = "{\"translations\":[{\"to\":\"fr\",\"text\":\"Tous les paramètres.\"}]}";
        AbstractDLTranslator translator = new DLTranslator_m2m100();
        String text = translator.parseTranslation(result);
        assertEquals("Tous les paramètres.", text);
    }
}
