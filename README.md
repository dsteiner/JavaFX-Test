## JavaFX-Test 

Build and Run a  JavaFX  Sample Application 

(which calculates the x/y coordinates of a unknown Point C by two given coordinates of points  A and B and (Grade) angles in 
in direction to Point C)

* Test Maven-Build and -Running the App using
[javafx-maven-plugin](https://github.com/openjfx/javafx-maven-plugin)


* Tests (for Mac) creation of a DMG running the JavaFX test App

# Preferenes

* Installed OpendJDK
* Installed externally downloaded JavaFX jmods and native dylib  files (downloaded from https://openjfx.io/openjfx-docs/modular -> https://gluonhq.com/products/javafx/)


Good to know: https://devdocs.io/openjdk~21/

## Build & Run (javafx-maven-plugin)

    mvn clean package

(build and run)

    mvn javafx:run

run - mit externen javafx module (export PATH_TO_FX=/Users/dieter/Development/programme/javafx-sdk-24.0.2/lib )

__$PATH_TO_FX__ beinhaltet die native OS *dylib* files

    java \
    -Djava.library.path=$PATH_TO_FX \
    --add-modules javafx.controls \
    --module-path $PATH_TO_FX \
    --enable-native-access=javafx.graphics  \
    -cp target/Trigonometrie-1.0-SNAPSHOT.jar \
    org.example.TriangulationFX



## baut eine JRE mit der FX App include

    mvn javafx:jlink 

run

    target/hellofx/bin/launcher


## bauen der DMG icons

Icons aller benötiger Größen vorbereiten

    mkdir src/main/icons/MyIcon.iconset
    cd src/main/icons

    sips -z 16 16     icon.png --out MyIcon.iconset/icon_16x16.png
    sips -z 32 32     icon.png --out MyIcon.iconset/icon_16x16@2x.png
    sips -z 32 32     icon.png --out MyIcon.iconset/icon_32x32.png
    sips -z 64 64     icon.png --out MyIcon.iconset/icon_32x32@2x.png
    sips -z 128 128   icon.png --out MyIcon.iconset/icon_128x128.png
    sips -z 256 256   icon.png --out MyIcon.iconset/icon_128x128@2x.png
    sips -z 256 256   icon.png --out MyIcon.iconset/icon_256x256.png
    sips -z 512 512   icon.png --out MyIcon.iconset/icon_256x256@2x.png
    sips -z 512 512   icon.png --out MyIcon.iconset/icon_512x512.png
    cp icon.png              MyIcon.iconset/icon_512x512@2x.png  # Originalgröße (1024x1024)
icns Datei erzeugen

    iconutil -c icns MyIcon.iconset

## bauen einer MAC-DMG (Maven)

    mvn javafx:jlink

run

    target/hellofx/bin/launcher

## baut eine Mac-DMG (mit jpackage)
    mvn clean package

### OHNE  java in dmg included (externe JavaFX jmods)

externe javafx module (export PATH_TO_FX=/Users/dieter/Development/programme/javafx-sdk-24.0.2/lib )

    jpackage \
    --type dmg \
    --name Triangulation \
    --input target \
    --main-jar Trigonometrie-1.0-SNAPSHOT.jar \
    --main-class org.example.TriangulationFX \
    --java-options "-Djava.library.path=$PATH_TO_FX --enable-native-access=javafx.graphics --module-path $PATH_TO_FX --add-modules javafx.controls,java.base,javafx.graphics,javafx.base" \
    --icon src/main/icons/MyIcon.icns

### MIT  java in dmg included (internes JavaFX jmods included in OpenJdk 24)
Installieren OpenJdk21 (MaC)

    brew install openjdk

Bauen eines OpenJDk21 JRE-images mit JavaFX module
    
    jlink \
    --module-path "/Library/Java/JavaVirtualMachines/openjdk.jdk" \
    --add-modules java.base,javafx.controls,java.desktop,javafx.graphics,javafx.base \
    --output custom-runtime

DMG bauen

    jpackage \
    --type dmg \
    --name Triangulation \
    --input target \
    --main-jar Trigonometrie-1.0-SNAPSHOT.jar \
    --main-class org.example.TriangulationFX \
    --icon src/main/icons/MyIcon.icns \
    --runtime-image custom-runtime