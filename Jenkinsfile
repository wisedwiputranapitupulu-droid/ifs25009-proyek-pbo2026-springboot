pipeline {
    agent any
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build & Test') {
            steps {
                sh 'chmod +x mvnw'
                sh '''
                    REPO="${MAVEN_LOCAL_REPO:-$WORKSPACE/.m2/repository}"
                    mkdir -p "$REPO"
                    ./mvnw -B clean verify -Pproduction -Dmaven.repo.local="$REPO"
                '''
            }
            post { always {
                junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                archiveArtifacts allowEmptyArchive: true, artifacts: 'target/site/jacoco/**'
            } }
        }
        stage('Trivy') { steps { sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 --skip-dirs .m2 .' } }
        stage('SonarQube Analysis') { steps { withSonarQubeEnv('SonarQube') { sh 'sonar-scanner' } } }
        stage('Quality Gate') {
            steps { timeout(time: 10, unit: 'MINUTES') { waitForQualityGate abortPipeline: true } }
        }
        stage('Package') {
            steps { sh 'cp target/*-1.0.0.jar app.jar && zip -j latest-app.zip app.jar' }
        }
        stage('Publish') {
            steps {
                archiveArtifacts artifacts: 'app.jar,latest-app.zip', fingerprint: true
                echo "ARTIFACT_URL=${env.ARTIFACT_URL}"
            }
        }
        stage('Deploy Delcom') {
            steps {
                sh '''
                    curl --fail -sS -X POST -H "Authorization: Bearer $DEPLOY_TOKEN" "$URL_REDEPLOY"
                    for i in $(seq 1 60); do
                        sleep 10
                        status=$(curl --fail -sS -H "Authorization: Bearer $DEPLOY_TOKEN" "$URL_PROGRESS")
                        echo "$status"
                        case "$status" in
                            *FAILED*) exit 1 ;;
                            *SUCCESS*) exit 0 ;;
                        esac
                    done
                    exit 1
                '''
            }
        }
    }
}
