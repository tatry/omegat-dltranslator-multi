Forked from [miurahr/omegat-dltranslator](https://codeberg.org/miurahr/omegat-dltranslator).

Changes:
- Add support for NLLB-200 model.
- Allow to configure server address and port (each model has own config).
- Allow to simultaneously query each model (so every model is registered as a separate plugin).
- Little optimisation that query for supported language codes/names only once instead twice each query.

Original README below.

---

# DLTranslator MT connector plugin for OmegaT

DLTranslator is a python project that runs AI translation server on PC.
https://codeberg.org/miurahr/dltranslator

It runs AI translation function only 3 steps.

DLTranslator MT connector is the plugin to use it on OmegaT.

## License

DLTranslator MT connector plugin for OmegaT is distributed unser GPLv3.



