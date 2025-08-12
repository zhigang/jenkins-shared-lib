/**
 * 推送Docker镜像的全局函数
 * 示例:
 * pushDockerImage([
 *  baseImage: 'my-app',
 *  targetImage: 'docker-registry.example.com/my-app',
 *  imageVerion: '1.0.0',
 *  dockerArgs: 'H tcp://192.168.1.200:2375',
 *  credentialsID: 'docker-credentials',
 *  pushLatest: false
 * ])
 * @param params 包含以下键的Map:
 * - baseImage: 基础镜像名称
 * - targetImage: 目标镜像名称
 * - imageVerion: 镜像版本，默认为 'latest'
 * - dockerArgs: 传递给Docker命令的额外参数，默认为空
 * - credentialsID: 用于Docker登录的凭据ID，默认为空
 * - pushLatest: 是否同时推送 'latest' 标签，默认为 false
 * @throws 如果未提供 baseImage 或 targetImage，将抛出错误
 */
void call(Map params) {
    String baseImage = params.baseImage
    String targetImage = params.targetImage
    String imageVerion = params.imageVerion ?: 'latest'
    String dockerArgs = params.dockerArgs ?: ''
    String credentialsID = params.credentialsID ?: ''
    boolean pushLatest = params.pushLatest ?: false

    if (!baseImage || !targetImage) {
        error 'baseImage and targetImage must be provided'
    }

    timeout(time: 10, unit: 'MINUTES') {
        echo "docker push image: ${targetImage}:${imageVerion}"
        String[] parts = "${targetImage}".split('/')
        String registry = parts[0]
        String registryPath = parts[1]
        echo "registry: ${registry}; namespace:${registryPath}"
        sh "docker $dockerArgs tag ${baseImage}:${imageVerion} ${targetImage}:${imageVerion}"
        if (pushLatest) {
            sh "docker $dockerArgs tag ${targetImage}:${imageVerion} ${targetImage}:latest"
        }
        try {
            if ("$credentialsID".trim() == '') {
                sh "docker $dockerArgs push ${targetImage}:${imageVerion}"
                if (pushLatest) {
                    sh "docker $dockerArgs push ${targetImage}:latest"
                }
            } else {
                withCredentials([usernamePassword(
                    credentialsId: "${credentialsID}",
                    passwordVariable: 'password',
                    usernameVariable: 'username')]) {
                    sh "echo $password | docker $dockerArgs login ${registry} -u $username --password-stdin"
                    sh "docker $dockerArgs push ${targetImage}:${imageVerion}"
                    if (pushLatest) {
                        sh "docker $dockerArgs push ${targetImage}:latest"
                    }
                }
            }
        } catch (err) {
            echo "Push Docker Image Failed: ${err}"
            throw err
        } finally {
            sh "docker $dockerArgs image rm ${targetImage}:${imageVerion}"
            if (pushLatest) {
                sh "docker $dockerArgs image rm ${targetImage}:latest"
            }
        }
    }
}
