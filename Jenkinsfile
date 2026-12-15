// Pipeline Jenkins 8 stage sesuai deskripsi proyek PBO 2026.
// Variabel lingkungan diisi di item Jenkins ("Prepare an environment for the run") dari Detail Website Delcom:
//   URL_REDEPLOY, URL_PROGRESS, DEPLOY_TOKEN, WEBSITE_ID, MAVEN_LOCAL_REPO, ARTIFACT_URL
// CATATAN: stage Deploy di bawah mengikuti pola umum (POST redeploy + polling progress).
// Cocokkan nama header/field JSON dengan panduan praktikum4/delcom-cicd-pbo.md bila berbeda.
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('1. Checkout') {
            steps {
                checkout scm
            }
        }

        stage('2. Build & Test') {
            steps {
                sh './mvnw -B -Dmaven.repo.local=${MAVEN_LOCAL_REPO:-.m2/repository} clean verify -Pproduction'   // JaCoCo 100% wajib lulus
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    archiveArtifacts allowEmptyArchive: true, artifacts: 'target/site/jacoco/**'
                }
            }
        }

        stage('3. Trivy') {
            steps {
                sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 .'
            }
        }

        stage('4. SonarQube Analysis') {
            steps {
                // 'SonarQube' = nama server pada Manage Jenkins > System; sesuaikan bila berbeda.
                withSonarQubeEnv('SonarQube') {
                    sh 'sonar-scanner'
                }
            }
        }

        stage('5. Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('6. Package') {
            steps {
                sh '''
                    JAR=$(ls target/*.jar | grep -v '\\.original$' | head -n 1)
                    cp "$JAR" app.jar
                    rm -f latest-app.zip
                    zip -q latest-app.zip app.jar
                '''
            }
        }

        stage('7. Publish') {
            steps {
                archiveArtifacts artifacts: 'latest-app.zip, app.jar', fingerprint: true
                echo "ARTIFACT_URL = ${env.ARTIFACT_URL}"
            }
        }

        stage('8. Deploy') {
            steps {
                sh '''
                    set -e
                    curl -fsS -X POST "$URL_REDEPLOY" \
                         -H "Authorization: Bearer $DEPLOY_TOKEN" \
                         -H "Content-Type: application/json" \
                         -d "{\\"website_id\\":\\"$WEBSITE_ID\\",\\"artifact_url\\":\\"$ARTIFACT_URL\\"}"
                    echo
                    for i in $(seq 1 60); do
                        RESP=$(curl -fsS "$URL_PROGRESS" -H "Authorization: Bearer $DEPLOY_TOKEN" || true)
                        echo "[deploy] $RESP"
                        case "$RESP" in
                            *SUCCESS*|*success*|*DONE*|*done*) exit 0 ;;
                            *FAILED*|*failed*|*ERROR*|*error*) exit 1 ;;
                        esac
                        sleep 10
                    done
                    echo "Deploy melewati batas waktu (IN_PROGRESS terus): cek log Delcom dan .env website."
                    exit 1
                '''
            }
        }
    }
}
