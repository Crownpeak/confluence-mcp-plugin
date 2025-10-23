pluginManagement {
    repositories {
        val artifactory_hosting_username: String by settings
        val artifactory_hosting_password: String by settings
        maven(url = "https://artifactory.e-spirit.hosting/artifactory/repo/") {
            credentials {
                // Do NOT edit these lines since the credentials will be read from the local Gradle configuration.
                username = artifactory_hosting_username
                password = artifactory_hosting_password
            }
        }
    }
}

val rootProjectName: String by settings

if (rootProjectName.isEmpty()) {
    throw GradleException("Property 'rootProjectName' in gradle.properties must not be empty!")
}
rootProject.name = rootProjectName