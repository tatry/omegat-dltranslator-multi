package tokyo.northside.omegat.dlt;

public class DLTranslator_mBart50 extends AbstractDLTranslator {

    private static final String ModelName = "mbart50";

    public DLTranslator_mBart50() {
        super();
    }

    @Override
    public String getName() {
        return BUNDLE.getString("MT_ENGINE_DLTRANSLATOR_MBART50");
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
