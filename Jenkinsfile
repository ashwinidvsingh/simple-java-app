pipeline {
    agent any

    tools {
        // Must exactly match the name in Manage Jenkins -> Tools -> Maven installations
        maven 'maven-latest'
    }

    // environment {
    //     // Docker Hub credential (username + access token) stored in Jenkins
    //     DOCKERHUB_CREDENTIALS = credentials('dockerhub-creds')
    //     IMAGE_NAME = 'ashwinidvsingh/docker-push-repo'
    //     IMAGE_TAG  = '1.0'
    // }

    stages {
        stage('versioning application') {
            steps {
                script {
                    sh 'mvn build-helper:parse-version versions:set -DnewVersion=\\\${parsedVersion.majorVersion}.\\\${parsedVersion.minorVersion}.\\\${parsedVersion.nextIncrementalVersion} versions:commit' 
                    def matcher = readFile('pom.xml') =~ '<version>(.+)</version>'
                    def version = matcher[0][1]
                    env.IMAGE_NAME = "ashwinidvsingh/docker-push-repo:${version}-${BUILD_NUMBER}"
                }
            }
        }
        stage('Commit Version to Git') {
            steps {
                script {
                    // 1. Configure Git identity for the commit
                    sh '''
                        git config user.name "Jenkins CI"
                        git config user.email "jenkins@your-domain.com"
                    '''

                    // 2. Stage the version change (pom.xml and any versions:set backups)
                    sh 'git add pom.xml'

                    // 3. Commit — || echo prevents failure when there are no changes
                    sh 'git commit -m "ci: bump patch version [skip ci]" || echo "No changes to commit"'

                    // 4. Push using Jenkins credentials (token masked in logs)
                    withCredentials([usernamePassword(
                        credentialsId: 'GITHUB_CREDS',
                        usernameVariable: 'GIT_USER',
                        passwordVariable: 'GIT_PASS'
                    )]) {
                        sh '''
                            git config credential.helper '!f() { echo "username=${GIT_USER}"; echo "password=${GIT_PASS}"; }; f'
                            git push https://github.com/ashwinidvsingh/simple-java-app.git HEAD:jenkins-push-ec2-dockercompose
                        '''
                    }
                }
            }
        }
        stage('Build with Maven') {
            steps {
                echo 'Building the project with Maven...'
                // -B = batch mode (cleaner logs for Jenkins)
                // clean package = clean previous builds and package the new .jar
                sh 'mvn clean package'
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building the Docker image...'
                sh 'docker build -t $IMAGE_NAME .'
            }
        }

        stage('Docker Push') {
            steps {
                echo 'Logging into Docker Hub and pushing the image...'
                // Password is read from the credential binding, never hardcoded
                sh 'echo "$DOCKERHUB_CREDENTIALS_PSW" | docker login -u "$DOCKERHUB_CREDENTIALS_USR" --password-stdin'
                sh 'docker push $IMAGE_NAME'
            }
        }
        stage('Deploy to EC2'){
            steps {
                script{
                    echo "connecting to ssh..."
                    sshagent(credentials: ['ec2-user-creds']) {
                        def ec2Host = "ubuntu@ec2-54-79-58-135.ap-southeast-2.compute.amazonaws.com"
                        def dockerComposeCmd = "bash ./dockerCommand.sh ${IMAGE_NAME}"
                        sh "scp -o StrictHostKeyChecking=no dockerCommand.sh ${ec2Host}:/home/ubuntu/"
                        sh "scp -o StrictHostKeyChecking=no docker-compose.yaml ${ec2Host}:/home/ubuntu/"
                         sh "ssh -o StrictHostKeyChecking=no ${ec2Host} ${dockerComposeCmd}"
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully! Image pushed to Docker Hub.'
        }
        failure {
            echo 'Pipeline failed. Check the logs above.'
        }
        always {
            // Remove credentials from the agent after the run
            sh 'docker logout || true'
        }
    }
}
