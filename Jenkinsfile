// Runs the tests on Jenkins. The app must be running on the same computer (port 8080).
pipeline {
    agent any

    parameters {
        string(name: 'TAGS', defaultValue: '',
               description: 'Tests to run, for example @m6, @m6 and @api, @smoke. Empty runs all tests.')
    }

    options {
        disableConcurrentBuilds()
        timeout(time: 60, unit: 'MINUTES')
    }

    environment {
        ADMIN_PASSWORD = credentials('qa-admin-password')
        CLIENT_PASSWORD = credentials('qa-client-password')
    }

    stages {
        stage('Check the app') {
            steps {
                bat 'curl --fail --silent --show-error http://localhost:8080/api/health'
            }
        }

        stage('Run the tests') {
            steps {
                // failed tests turn the build yellow (unstable), red means the tests could not run
                bat '.\\mvnw.cmd -B clean test -Dmaven.test.failure.ignore=true "-Dcucumber.filter.tags=%TAGS%"'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    allure commandline: 'allure', results: [[path: 'target/allure-results']]
                    archiveArtifacts 'target/cucumber-report.html'
                }
            }
        }
    }
}
