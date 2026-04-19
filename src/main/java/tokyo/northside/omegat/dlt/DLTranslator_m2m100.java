package tokyo.northside.omegat.dlt;

public class DLTranslator_m2m100 extends AbstractDLTranslator {

    private static final String ModelName = "m2m100";

    public DLTranslator_m2m100() {
        super();
    }

    @Override
    public String getName() {
        return BUNDLE.getString("MT_ENGINE_DLTRANSLATOR_M2M100");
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
