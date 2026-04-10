pipeline {
    agent any

    tools {
        maven 'maven3'
    }

    stages {
        stage('拉取代码') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/你的用户名/你的项目.git'
            }
        }

        stage('构建打包') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('运行 Spring Boot') {
            steps {
                sh '''
                    # 停掉旧进程（如果有）
                    pkill -f "spring-boot" || true

                    # 运行新 jar
                    nohup java -jar target/*.jar > app.log 2>&1 &
                '''
            }
        }
    }

    post {
        success {
            echo '✅ Spring 项目部署成功！'
        }
        failure {
            echo '❌ 构建失败，请检查日志'
        }
    }
}