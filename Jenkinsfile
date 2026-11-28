
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        COMPOSE_PROJECT_NAME = 'banking-automation'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Verify Environment'){
            steps {
                sh '''
                   echo "Environment: $ENV"
                   echo "Browser: $BROWSER"
                   echo "Headless: $HEADLESS"

                   echo "Java version:"
                   java -version
                   '''
            }
        }

        stage('Build') {
            steps {
                sh 'chmod +x gradlew'
                sh './gradlew clean compileTestJava'
            }
        }

        stage('Validate TestNG Suite') {
            steps {
                sh '''
                    echo "Checking TestNG suite..."

                    ls -l src/test/e2e-suite.xml

                    echo "Checking compiled test classes..."

                    find build/classes/java/test -type f -name "*.class" | head -30
                '''
            }
        }

        stage('E2E Automation') {
            steps {
                sh './gradlew e2eTest'
            }
        }

        stage('Verify Extent Report') {
            steps {
                sh '''
                    echo "Current workspace:"
                    pwd

                    echo "Searching for ExtentReport.html:"
                    find . -type f -iname "*ExtentReport*.html" -print

                    echo "Checking test-output directory:"
                    ls -lah test-output/ || true
                '''
            }
        }
    }

    post {
        always {
            // Publish Extent HTML Report
            echo 'Publishing Extent Report..........'

            publishHTML(target: [
                reportDir: 'test-output/reports/test',
                reportFiles: 'ExtentReports.html',
                reportName: 'Parabank Automation Extent Report',
                keepAll: true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])

            // Preserve reports and execution artifacts
            archiveArtifacts(
                artifacts: 'test-output/reports/test/**/*',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'Parabank automation pipeline passed!'
        }

        failure {
            echo 'Parabank automation pipeline failed!'
        }
    }
}
