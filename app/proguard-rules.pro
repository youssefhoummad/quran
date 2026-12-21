# R8 rules for the Quran app.
#
# The app uses no reflection, no JSON binding library and no serialization framework: the mushaf, the tafsir and the word
# glosses are read with org.json (JSONObject/JSONArray, plain classes and methods), the preferences are SharedPreferences,
# and the only classes named in the manifest (QuranApplication, MainActivity, RecitationService) are kept automatically by
# the Android Gradle plugin. Compose ships its own consumer rules with the libraries. So nothing here has to be kept by
# hand; the file exists because the release build type names it, and to hold the few attributes that reflection-free code
# still relies on at runtime.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-dontoptimize
