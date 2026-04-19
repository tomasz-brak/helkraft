
plugins {
    id("com.gtnewhorizons.gtnhconvention")
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.44")
    annotationProcessor("org.projectlombok:lombok:1.18.44")

    testCompileOnly("org.projectlombok:lombok:1.18.44")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.44")

    compileOnly("org.jetbrains:annotations:26.0.2")
}
