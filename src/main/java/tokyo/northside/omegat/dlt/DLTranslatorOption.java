package tokyo.northside.omegat.dlt;

public class DLTranslatorOption {
    public static final String M2M100_MODEL = "m2m100";
    public static final String MBART50_MODEL = "mbart50";

    private static final String BASE_URL = "http://localhost:";
    private static final String API_VERSION = "/v1/";
    private static final String TRANSLATE_METHOD = "/translate";

    private String modelName;
    private String port;

    public DLTranslatorOption(String port, String modelName) {
        this.port = port;
        this.modelName = modelName;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public void setPort(String port) {
        this.port = port;
    }

    public String getPort() {
        return port;
    }

    public String getUrl() {
        return BASE_URL + port + API_VERSION + modelName + TRANSLATE_METHOD;
    }
}
