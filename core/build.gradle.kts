dependencies {
    implementation("com.google.code.gson:gson:${property("gson_version")}")
    implementation("org.slf4j:slf4j-api:${property("slf4j_version")}")

    testImplementation("org.junit.jupiter:junit-jupiter:${property("junit_version")}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
