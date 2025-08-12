/*
 * 检查数组中是否存在指定值
 * 示例：
 * checkExists('a,b,c', 'b') // 返回 true
 * checkExists('a,b,c', 'd') // 返回 false
 * @param arrayStr 逗号分隔的字符串数组
 * @param value 要检查的值
 * @return 如果存在返回 true，否则返回 false
 */
boolean call(String arrayStr, String value) {
    vars = arrayStr.split(',')
    for (var in vars) {
        if (var.toUpperCase() == value.toUpperCase()) {
            return true
        }
    }
    return false
}
