To build and run this project, you need to add the `libstreaming` library as a dependency in your Android project. Follow these steps:

1.  **Add the JitPack repository to your project.**
    Open your root `build.gradle` file (the one in the project's root directory) and add the following `maven` block to the `allprojects` section:

    ```gradle
    allprojects {
        repositories {
            google()
            jcenter()
            maven { url "https://jitpack.io" }
        }
    }
    ```

2.  **Add the `libstreaming` dependency to your app.**
    Open your app-level `build.gradle` file (usually located at `app/build.gradle`) and add the following line to the `dependencies` section:

    ```gradle
    dependencies {
        implementation 'com.github.fyhertz:libstreaming:2.6.1'
        // ... other dependencies
    }
    ```

3.  **Sync your project with Gradle files.**
    After adding the dependency, Android Studio will prompt you to sync your project. Click "Sync Now" to download and add the library to your project.

Once you have completed these steps, you should be able to build and run the app on an Android device.
