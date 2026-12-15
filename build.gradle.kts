
plugins {
    id("com.gtnewhorizons.gtnhconvention")
}

dependencies {
    testImplementation ("org.junit.jupiter:junit-jupiter-api:5.9.2")
    testRuntimeOnly ("org.junit.jupiter:junit-jupiter-engine:5.9.2")
    testRuntimeOnly ("org.junit.platform:junit-platform-launcher:1.9.2")
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}