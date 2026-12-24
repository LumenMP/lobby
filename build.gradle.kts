plugins {
    java
}

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://repo.papermc.io/repository/maven-public/")
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

dependencies {
    compileOnly("dev.lumenmp.paper:paper-api:0.0.1")
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

tasks {
    compileJava {
        options.compilerArgs.add("-parameters")
    }

    processResources {
        val version = project.version.toString()
        inputs.property("version", version)
        filesMatching("plugin.yml") {
            expand("version" to version)
        }
    }
}
