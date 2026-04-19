package tokyo.northside.omegat.dlt;

public class DLTranslator_nllb200 extends AbstractDLTranslator {

    private static final String ModelName = "nllb200";

    public DLTranslator_nllb200() {
        super();
    }

    @Override
    public String getName() {
        return BUNDLE.getString("MT_ENGINE_DLTRANSLATOR_NLLB200");
    }

    @Override
    protected String getPreferenceName() {
        return ALLOW_DL_TRANSLATOR + "_" + ModelName;
    }

    @Override
    protected String getUrlModelName() {
        return ModelName;
    }
}
