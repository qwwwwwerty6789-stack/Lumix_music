LU-MUSIC - GitHub Actions APK build package

IMPORTANT: Extract this ZIP first. Upload the CONTENTS of this folder to the ROOT of your GitHub repository,
not the ZIP file itself. Keep the hidden .github folder and its workflows/build-apk.yml file.

Expected repository root:
  .github/workflows/build-apk.yml
  app/
  gradle/wrapper/gradle-wrapper.properties
  build.gradle.kts
  settings.gradle.kts
  gradle.properties

After committing to the main branch, open the Actions tab. The workflow builds a debug APK and uploads it
as an artifact named LU-MUSIC-debug-APK. The source archive does not include gradlew/gradle-wrapper.jar;
the workflow installs Gradle 8.9 directly, so it does not depend on the missing wrapper files.
